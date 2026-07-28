# Chapter 9D — Strategy Selection Engine

## 1. Purpose

The Learning Diagnosis Engine (Chapter 9C) already knows the student's
current learning condition in plain, teacher-readable terms: learning
style, learning foundation, knowledge readiness, retention, reasoning
ability, confidence, motivation, learning momentum, learning stability,
and cognitive load.

Chapter 9D turns that diagnosis into a single decision: **which teaching
strategy fits this student right now.** It evaluates every registered
teaching strategy against the diagnosis, ranks them, and returns the
winner plus its alternatives, a confidence reading, and a teacher-facing
summary — packaged as one `StrategyResult`. It never builds an execution
plan, never generates a quiz, hint, or lesson, and never talks to the
student directly. Execution planning is explicitly deferred to Chapter
9E.

## 2. Why Strategy Selection is separate from Learning Diagnosis

Diagnosis (9C) and Strategy Selection (9D) answer two different
questions:

| Chapter | Question it answers | Output type |
|---|---|---|
| 9C — Learning Diagnosis | "In plain educational terms, what does this student's learning condition look like?" | `LearningDiagnosisResult` (ten categorical labels) |
| 9D — Strategy Selection | "Given that condition, which teaching strategy fits best?" | `StrategyResult` (a ranked strategy choice, never a lesson or plan) |

Keeping them separate means each chapter has exactly one reason to
change. The diagnosis vocabulary can be retuned (new thresholds, new
heuristics) without silently changing which strategies get recommended,
and the strategy-scoring formulas inside each `TeachingStrategy` can be
retuned without touching a single diagnosis classification. It also
keeps the one-way dependency chain intact: 9A → 9B → 9C → 9D, each
chapter consuming only the previous chapter's finished output, never
reaching backward past it.

## 3. Why the engine receives only LearningDiagnosis

The chapter brief is explicit: *"The engine receives ONLY
LearningDiagnosis. Never directly call Prediction Engine, Explainability
Engine, DecisionContext, Reasoning Engine, Memory, Knowledge Graph."*

This is enforced structurally, not just by convention:

- `StrategySelectionEngine`'s constructor accepts only a list of
  `TeachingStrategy` candidates plus a `StrategyAnalyzer`, a
  `StrategySelector`, and a `StrategyFactory` — there is no field, no
  injected repository, no client for any earlier module.
- `StrategyContext.from(LearningDiagnosisResult)` is the *only*
  construction path into this package's working data. It copies every
  value it needs out of the `LearningDiagnosisResult` (and its embedded
  `LearningDiagnosisProfile`) once, at construction time, and holds no
  live reference back into `LearningDiagnosisResult` or anything
  upstream of it.
- Every `TeachingStrategy` implementation reads a `StrategyContext`
  only — never a raw `LearningDiagnosisResult` or anything further
  upstream — keeping the boundary intact even at the
  individual-strategy level.
- Because nothing downstream ever receives a `ReasoningResult`,
  `DecisionContext`, `PredictionResponse`, or memory/knowledge-graph
  object, there is no code path by which Chapter 9D could reach past
  Chapter 9C, even accidentally.

This mirrors exactly how `LearningDiagnosisContext.from(ReasoningResult)`
plays the same "one extraction, no live reference" role for Chapter 9C
against Chapter 9B.

## 4. Why strategy selection is separated from execution planning

`StrategyResult` deliberately has no `executionPlan`, `quiz`, `hint`, or
`lesson` field, and never will. Every field on it describes *which
strategy was chosen and why* — never *how to carry it out*. Adding an
execution-shaped field would collapse this chapter into Chapter 9E's
Execution Planning Engine, defeating the purpose of having two chapters:
a strategy choice should be able to change (a retuned scoring formula, a
new candidate strategy) without silently changing how a chosen strategy
gets executed, and vice versa.

Chapter 9E will consume `StrategyResult` as its own sole input — the
same one-way, single-input relationship this chapter has with
`LearningDiagnosisResult` (see §7).

## 5. Why multiple strategies are ranked

`StrategyAnalyzer` evaluates *every* registered `TeachingStrategy` bean
against the same `StrategyContext`, not just the first one that seems
plausible. `StrategySelector` then sorts all of them into a
`StrategyRanking` by overall score, descending. Two things fall out of
this that a "pick the first match" approach would lose:

- **A real alternative list.** `StrategyResult#alternativeStrategies()`
  is only meaningful because every candidate was actually scored, not
  guessed at. A teacher or a future Chapter 9E can see not just what was
  chosen, but what else was close.
- **A margin to reason about.** `StrategyRanking#topMargin()` — the gap
  between the winning score and the runner-up — is what lets
  `StrategyConfidence` distinguish a clear win from a close call. A
  single-candidate evaluation could never expose that signal.

## 6. Why confidence is calculated

`StrategyConfidence` answers a different question than
`LearningDiagnosisConfidence#isReliable()` does. The diagnosis's own
confidence says "how much should you trust the diagnosis itself." Strategy
confidence asks: given that diagnosis's reliability, and how clearly the
winning strategy beat its closest alternative, how much should a caller
trust *this particular strategy pick*? A close race between the top two
candidates should read as lower confidence even when the source
diagnosis was itself highly reliable — an ambiguous strategy choice
doesn't become less ambiguous just because the diagnosis behind it was
solid. `StrategyFactory` blends the two (`0.6 * diagnosisReliability +
0.4 * rankingMargin`) so both signals matter, weighted toward trusting
the diagnosis a bit more than the ranking gap.

## 7. Architecture Diagram

```
                 ┌───────────────────────────────┐
                 │ Chapter 9C: LearningDiagnosisResult │
                 └───────────────┬───────────────┘
                                 │  (sole input, read-only)
                                 ▼
                 ┌───────────────────────────────┐
                 │    StrategySelectionEngine     │
                 │   (coordinates the pipeline)   │
                 └───────────────┬───────────────┘
                                 │
      extract                   │                assemble
 ┌───────────────────────────────┼───────────────────────────────┐
 ▼                                                                ▼
┌────────────────┐  evaluate  ┌──────────────────┐  rank  ┌──────────────┐  build  ┌────────────────┐
│StrategyContext  │───────────▶│StrategyAnalyzer  │───────▶│StrategySelector│───────▶│StrategyFactory │
│(from Diagnosis) │            │(scores every     │        │(sorts, picks  │        │(confidence/    │
│                 │            │ TeachingStrategy) │        │ the winner)   │        │ summary/       │
└─────────────────┘            └──────────────────┘        └──────────────┘        │ explanation)   │
                                                                                     └────────┬────────┘
                                                                                              ▼
                                                                            ┌─────────────────────────┐
                                                                            │      StrategyResult      │
                                                                            │           STOP           │
                                                                            └────────────┬─────────────┘
                                                                                          │
                        ┌─────────────────────────────────────────────────────────────────┼───────────────────────────┐
                        ▼                                                                  ▼                            ▼
              StrategySelectionService                                        StrategyHistoryService         StrategyAuditService
              (orchestrates persistence,                                         (History table)                (Audit table)
               metrics, events)                                                          │                                │
                        │                                                                ▼                                ▼
                        ▼                                                       StrategyHistoryRepository       StrategyAuditRepository
              StrategyMetrics
              StrategyEventPublisher
              (Started/Selected/Stored/Audited/Failed)
```

`StrategyController` sits in front of all of this: `POST /select` looks
up the student's latest `DecisionContext`, runs it through the real
`ReasoningService` to obtain a fresh `ReasoningResult`, hands that to the
real `LearningDiagnosisService` for a fresh `LearningDiagnosisResult`,
and only then hands that to `StrategySelectionService`. The four read
endpoints are thin pass-throughs to the History/Audit/Metrics services.

## 8. Sequence Diagram — `POST /api/v1/strategy/select`

```
Client        Controller     DecisionContext  ReasoningService DiagnosisService SelectionService  Engine  Analyzer/Selector/Factory History/Audit/Metrics EventPublisher
  │               │               Service            │                │              │             │               │                    │                  │
  │ POST /select  │                                   │                │              │             │               │                    │                  │
  ├──────────────▶│                                   │                │              │             │               │                    │                  │
  │               │ latestContextForStudent(studentId) │                │              │             │               │                    │                  │
  │               ├──────────────────────────────────▶│                │              │             │               │                    │                  │
  │               │◀──────────────────────────────────┤                │              │             │               │                    │                  │
  │               │        (404 if empty — return here)                │              │             │               │                    │                  │
  │               │ analyze(context)                                   │              │             │               │                    │                  │
  │               ├────────────────────────────────────────────────────▶              │             │               │                    │                  │
  │               │◀──────────────────────── ReasoningResult ──────────┤              │             │               │                    │                  │
  │               │ diagnose(reasoningResult)                                         │              │             │               │                    │                  │
  │               ├───────────────────────────────────────────────────────────────────▶              │             │               │                    │                  │
  │               │◀──────────────────────── LearningDiagnosisResult ──────────────────┤              │             │               │                    │                  │
  │               │ select(diagnosisResult)                                                          │             │               │                    │                  │
  │               ├───────────────────────────────────────────────────────────────────────────────────▶             │               │                    │                  │
  │               │                                                                                   │ publishSelectionStarted()      ├───────────────────▶│
  │               │                                                                                   │ select(diagnosisResult)         │                    │                  │
  │               │                                                                                   ├────────────▶│                    │                  │
  │               │                                                                                   │              │ from(result) → context              │
  │               │                                                                                   │              │ analyze(context, candidates) → profile│
  │               │                                                                                   │              │ select(profile) → ranking            │
  │               │                                                                                   │              │ build(context, ranking) → result     │
  │               │                                                                                   │◀─────────────┤                    │                  │
  │               │                                                                                   │ recordSelection(...)                                 │
  │               │                                                                                   ├───────────────────────────────────▶                  │
  │               │                                                                                   │ publishSelected()               ├───────────────────▶│
  │               │                                                                                   │ record(result) → history row                         │
  │               │                                                                                   ├───────────────────────────────────▶                  │
  │               │                                                                                   │ publishStored()                 ├───────────────────▶│
  │               │                                                                                   │ record(result) → audit row                           │
  │               │                                                                                   ├───────────────────────────────────▶                  │
  │               │                                                                                   │ publishAudited()                ├───────────────────▶│
  │               │◀─────────────────────── StrategyResult ──────────────────────────────────────────┤              │                    │                  │
  │               │ toDto(result)                                                                     │              │                    │                  │
  │               │ (StrategyMapper, not shown as a separate lane)                                   │              │                    │                  │
  │◀──────────────┤ 200 OK StrategyDTO                                                                │              │                    │                  │
```

On failure inside `engine.select(...)`, `StrategySelectionService` records
the failure in `StrategyMetrics`, publishes `StrategySelectionFailedEvent`,
and rethrows — it never swallows an engine failure into a fabricated
result.

## 9. Package Diagram

```
com.smart.tutor
├── strategy                           (Chapter 9D core — engine, analyzer, selector, factory, DTOs)
│   ├── StrategySelectionEngine        → depends on Analyzer, Selector, Factory, TeachingStrategy beans
│   ├── StrategyAnalyzer               → depends on nothing but TeachingStrategy (pure function)
│   ├── StrategySelector               → depends on nothing (pure function)
│   ├── StrategyFactory                → depends on decisioncontext.DecisionReason
│   ├── StrategyContext                → depends on diagnosis.LearningDiagnosisResult, diagnosis.LearningDiagnosisProfile
│   ├── StrategyProfile
│   ├── StrategyEvaluation
│   ├── StrategyScore
│   ├── StrategyRanking
│   ├── StrategyResult
│   ├── StrategySummary
│   ├── StrategyConfidence
│   ├── StrategyExplanation            → depends on decisioncontext.DecisionReason
│   ├── StrategyMapper                 → depends on strategy.dto.StrategyDTO
│   ├── StrategySelectionService       → depends on event.*, model.*, diagnosis.LearningDiagnosisResult
│   ├── StrategyHistoryService         → depends on model.StrategyHistory, repository.StrategyHistoryRepository
│   ├── StrategyAuditService           → depends on model.StrategyAudit, repository.StrategyAuditRepository
│   ├── StrategyMetrics
│   ├── StrategyMetricsService         → depends on StrategyHistoryService
│   ├── StrategyStatistics
│   ├── StrategyType                   (closed enum of the 14 supported strategies)
│   ├── TeachingStrategy               (common interface every strategy implements)
│   ├── dto
│   │   ├── StrategyDTO
│   │   └── StrategySelectRequest
│   └── impl                           (one @Component per StrategyType)
│       ├── VisualLearningStrategy
│       ├── CodeFirstStrategy
│       ├── TheoryFirstStrategy
│       ├── PracticeFirstStrategy
│       ├── RevisionStrategy
│       ├── InterviewPreparationStrategy
│       ├── ChallengeStrategy
│       ├── MemoryRecoveryStrategy
│       ├── ConfidenceBuildingStrategy
│       ├── AdaptiveDifficultyStrategy
│       ├── ProjectBasedLearningStrategy
│       ├── ConceptFirstStrategy
│       ├── ExampleFirstStrategy
│       └── InteractiveLearningStrategy
├── model                              (JPA entities — existing package, extended)
│   ├── StrategyHistory
│   └── StrategyAudit
├── repository                         (Spring Data repositories — existing package, extended)
│   ├── StrategyHistoryRepository
│   └── StrategyAuditRepository
├── event                              (existing package, extended)
│   ├── StrategyEventPublisher
│   ├── StrategySelectionStartedEvent
│   ├── StrategySelectedEvent
│   ├── StrategyStoredEvent
│   ├── StrategyAuditedEvent
│   └── StrategySelectionFailedEvent
├── controller                         (existing package, extended)
│   └── StrategyController             → depends on decisioncontext.DecisionContextService,
│                                          reasoning.ReasoningService, diagnosis.LearningDiagnosisService, strategy.*
├── diagnosis                          (Chapter 9C — read-only dependency, never modified)
├── reasoning                          (Chapter 9B — read-only dependency, never modified)
└── decisioncontext                    (Chapter 9A — read-only dependency, never modified)
```

Dependencies only ever point *upward* through the chapter numbering
(9D → 9C → 9B → 9A). Nothing in `diagnosis`, `reasoning`, or
`decisioncontext` imports anything from `strategy`.

## 10. Class Diagram (core `strategy` package)

```
┌──────────────────────────────┐        ┌───────────────────────────┐
│    StrategySelectionEngine    │──uses─▶│      StrategyAnalyzer      │
│ + select(LearningDiagnosis    │        │ + analyze(Context,        │
│   Result): StrategyResult     │        │   List<TeachingStrategy>) │
└───────────────┬────────────────┘       │   : StrategyProfile       │
                │ uses                   └───────────────────────────┘
                ▼
┌──────────────────────────────┐
│       StrategySelector        │
│ + select(Profile): Ranking    │
└───────────────┬────────────────┘
                │ uses
                ▼
┌──────────────────────────────┐
│        StrategyFactory        │
│ + build(Context, Ranking)     │
│   : StrategyResult            │
└───────────────┬────────────────┘
                │ produces
                ▼
┌────────────────────────────────────────────────────────────────┐
│                         StrategyResult                          │
│ strategyId, studentId, sessionId, diagnosisId                   │
│ confidence: StrategyConfidence                                  │
│ selectedStrategy: StrategyType, rankingScore, selectionReason   │
│ alternativeStrategies: List<StrategyType>                       │
│ teacherSummary: StrategySummary                                 │
│ explanation: StrategyExplanation                                │
│ ranking: StrategyRanking             (every candidate's score)  │
│ timestamp                                                        │
└────────────────────────────────────────────────────────────────┘

┌──────────────────────────────┐        ┌───────────────────────────┐
│        StrategyContext        │◀──from─│  LearningDiagnosisResult  │
│   (read-only extraction)      │        │        (Chapter 9C)       │
└──────────────────────────────┘        └───────────────────────────┘

┌────────────────────────────┐   implemented by   ┌─────────────────────────┐
│      TeachingStrategy       │◀───────────────────│ VisualLearningStrategy   │
│ + type(): StrategyType      │                     │ CodeFirstStrategy        │
│ + score(Context): double    │                     │ ... (14 total, one per  │
│ + rationale(Context): String│                     │      StrategyType)      │
└────────────────────────────┘                     └─────────────────────────┘

StrategySelectionService ──orchestrates──▶ StrategySelectionEngine
       │                                          │
       ├──▶ StrategyHistoryService ──▶ StrategyHistoryRepository ──▶ StrategyHistory (entity)
       ├──▶ StrategyAuditService   ──▶ StrategyAuditRepository   ──▶ StrategyAudit (entity)
       ├──▶ StrategyMetrics
       └──▶ StrategyEventPublisher ──▶ Started/Selected/Stored/Audited/Failed events

StrategyController ──▶ StrategySelectionService, StrategyMapper,
                        StrategyHistoryService, StrategyAuditService,
                        StrategyMetricsService
```

## 11. How Chapter 9E will consume StrategyResult

Chapter 9E (Execution Planning Engine) will depend on `StrategyResult`
exactly the way Chapter 9D depends on `LearningDiagnosisResult` today:

- **Single input boundary.** 9E's entry point will accept only a
  `StrategyResult` (most likely via a `StrategyContext`-style extraction
  type of its own) — never a `LearningDiagnosisResult`, `ReasoningResult`,
  or anything further back in the pipeline directly.
- **Reads the selection, adds execution.** 9E will read
  `selectedStrategy`, `rankingScore`, `selectionReason`, and
  `alternativeStrategies` as the *decision* it plans an execution path
  from — it will not re-evaluate or re-rank strategies, and it will not
  reach into `LearningDiagnosisResult` even though `StrategyResult`
  carries the originating `diagnosisId` for traceability. The full
  `ranking` field (every candidate's score, not just the winner's) is
  available if 9E ever needs a fallback strategy without asking 9D to
  re-run.
- **Confidence-aware.** 9E can use `StrategyConfidence#isReliable()` the
  same way this chapter uses `LearningDiagnosisConfidence#isReliable()`
  — to decide whether to execute a plan confidently or flag it as
  provisional.
- **Same STORE/EVENTS/API shape.** 9E is expected to follow this
  chapter's own pattern: an Execution Plan History table, an Execution
  Plan Audit table, Execution Plan Metrics, a
  Started/Completed/Stored/Audited/Failed event set, and a thin
  controller — all orchestrated by its own service layer, exactly
  mirroring `StrategySelectionService`.

This chapter's own boundary (`select, never execute`) is what makes that
clean handoff possible: everything 9E needs to decide *how to carry out*
the chosen strategy is already sitting on `StrategyResult`, and nothing
on it tempts 9E to skip ahead and pick a different strategy itself.

## 12. Quality & Testing Summary

- **Constructor injection** throughout; every `@Component`/`@Service`
  takes its collaborators via constructor, no field injection.
- **Repository Pattern** — `StrategyHistoryRepository` /
  `StrategyAuditRepository` are the only classes that talk to JPA
  directly.
- **Service Layer** — `StrategySelectionService` is the sole
  orchestrator; `StrategyHistoryService` / `StrategyAuditService` /
  `StrategyMetricsService` each own one persistence/observability
  concern.
- **DTO Pattern** — `StrategyDTO` / `StrategySelectRequest` are the only
  types that cross the HTTP boundary; internal records (`StrategyResult`,
  `Context`, `Profile`, `Ranking`) never leak directly into a JSON
  response.
- **Mapper Pattern** — `StrategyMapper` is the only class that flattens a
  `StrategyResult` into a `StrategyDTO`.
- **Factory Pattern** — `StrategyFactory` is the only supported way to
  build a `StrategyResult`.
- **Strategy Pattern** — every candidate is a stateless `TeachingStrategy`
  `@Component`; `StrategyAnalyzer` asks Spring for
  `List<TeachingStrategy>` rather than switching on `StrategyType` in an
  if/else chain, so adding, removing, or retuning a strategy never
  touches `StrategyAnalyzer`, `StrategySelector`, or `StrategyFactory`.
- **Thread safety** — `StrategyAnalyzer`, `StrategySelector`, and
  `StrategyFactory` are stateless and side-effect-free; every
  `TeachingStrategy` implementation is pure; `StrategyMetrics` uses
  `LongAdder`/`DoubleAdder` for safe concurrent updates.
- **Backward compatibility** — no file inside `diagnosis`, `reasoning`,
  `decisioncontext`, `model` (pre-existing entities), or `repository`
  (pre-existing repositories) was modified; every Chapter 9D file is
  additive.

Test coverage (`src/test/java/com/smart/tutor/strategy` and
`.../controller`):

| Test class | Covers |
|---|---|
| `StrategyContextTest` | `StrategyContext.from(LearningDiagnosisResult)` field-by-field extraction |
| `StrategyAnalyzerTest` | The 0.6/0.25/0.15 fit/confidence/consistency blend, clamping, per-candidate evaluation |
| `StrategySelectorTest` | Descending-score ranking, single-candidate ranking, no-candidates failure |
| `StrategyRankingTest` | `selected()`, `alternatives()`, `topMargin()`, empty-list rejection, defensive copy |
| `StrategySelectionEngineTest` | Extract → evaluate → rank → assemble sequencing, both real and mocked collaborators |
| `StrategyFactoryTest` | Confidence/summary/explanation assembly, finding codes, distinct strategy IDs |
| `StrategyHistoryServiceTest` | History row mapping, ordered queries, statistics aggregation incl. null-average handling |
| `StrategyAuditServiceTest` | Audit row mapping, warning finding counts, candidate counts, ordered queries |
| `StrategyMetricsTest` | Atomic counter accumulation and zero-sample-safe snapshot derivation |
| `StrategyMetricsServiceTest` | Live-metrics vs. durable-statistics separation |
| `StrategyControllerTest` | Controller routing/delegation with every collaborator mocked |
| `StrategyControllerIT` | Full real-Spring-context lifecycle across all five REST endpoints, with real `TeachingStrategy` beans |

## 13. What this chapter deliberately does NOT do

Per the chapter brief's own IMPORTANT section, none of the following
exist anywhere in this package, and none should be added without a new
chapter brief authorizing it:

- Execution Planning
- Execution Plans
- Adaptive Tutor behavior
- Reinforcement Learning
- Quiz generation
- Hint generation
- Lesson plan generation
- Any modification to Learning Diagnosis Engine, Reasoning Engine,
  DecisionContext, Prediction Engine, Explainability Engine, Memory, or
  Knowledge Graph

The output of this chapter is, and remains, only `StrategyResult`.
