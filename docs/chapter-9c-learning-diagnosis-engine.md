# Chapter 9C — Learning Diagnosis Engine

## 1. Purpose

The Reasoning Engine (Chapter 9B) already understands a student's current
cognitive state: learning stability, knowledge readiness, cognitive
readiness, memory status, and a coarse learning-state label
(`EARLY_STAGE` / `IMPROVING` / `STABLE` / `DECLINING` / `STRUGGLING`).

Chapter 9C converts that understanding into a formal **Learning
Diagnosis** — a set of plain, teacher-readable classifications describing
the student's current learning *condition*. It never chooses a tutoring
strategy, never plans an execution path, and never teaches. It reviews
the reasoning report and writes a diagnosis, the way an educational
specialist would review a case file. Strategy selection is explicitly
deferred to Chapter 9D.

## 2. Why Learning Diagnosis is separate from Reasoning

Reasoning (9B) and Diagnosis (9C) answer two different questions:

| Chapter | Question it answers | Output type |
|---|---|---|
| 9B — Reasoning | "What is this student's current cognitive state, numerically?" | `ReasoningResult` (state label + continuous 0.0–1.0 scores) |
| 9C — Diagnosis | "In plain educational terms, what does that state mean?" | `LearningDiagnosisResult` (ten categorical labels a teacher can read at a glance) |

Keeping them separate means each chapter has exactly one reason to
change. `ReasoningAnalyzer`'s formulas can be retuned without touching a
single diagnosis classification, and the diagnosis vocabulary
(`WEAK`/`MODERATE`/`STRONG`, `LOW`/`MEDIUM`/`HIGH`, and so on) can evolve
without ever touching how the underlying scores are computed. It also
keeps the one-way dependency chain intact: 9A → 9B → 9C, each chapter
consuming only the previous chapter's finished output, never reaching
backward past it.

## 3. Why Diagnosis consumes only ReasoningResult

The chapter brief is explicit: *"The engine receives ONLY
ReasoningResult. Never call Prediction Engine, Explainability Engine,
DecisionContext, Memory, Knowledge Graph directly."*

This is enforced structurally, not just by convention:

- `LearningDiagnosisEngine`'s constructor accepts only a
  `LearningDiagnosisAnalyzer` and a `LearningDiagnosisFactory` — there is
  no field, no injected repository, no client for any earlier module.
- `LearningDiagnosisContext.from(ReasoningResult)` is the *only*
  construction path into this package's working data. It copies every
  value it needs out of the `ReasoningResult` (and its embedded
  `ReasoningProfile`) once, at construction time, and holds no live
  reference back into `ReasoningResult` or anything upstream of it.
- Because nothing downstream ever receives a `DecisionContext`,
  `PredictionResponse`, or memory/knowledge-graph object, there is no
  code path by which Chapter 9C could reach past Chapter 9B, even
  accidentally.

This mirrors exactly how `ReasoningContext.from(DecisionContext)` plays
the same "one extraction, no live reference" role for Chapter 9B against
Chapter 9A.

## 4. Why Diagnosis does not select tutoring strategies

`LearningDiagnosisResult` deliberately has no `strategy`, `plan`,
`action`, or `recommendation` field, and never will. Every field on it is
a label describing *what the student's learning condition currently
looks like* — never *what to do about it*. Adding a prescriptive field
would collapse this chapter into Chapter 9D's Strategy Selection Engine,
defeating the purpose of having two chapters in the first place: a
diagnosis should be able to change (new thresholds, refined heuristics)
without silently changing what strategies get recommended, and vice
versa.

Chapter 9D will consume `LearningDiagnosisResult` as its own sole input —
the same one-way, single-input relationship this chapter has with
`ReasoningResult` (see §7).

## 5. Why Diagnosis is stored historically

Three separate, durably-queryable views are kept, matching the chapter
brief's STORE section:

- **Diagnosis History** (`LearningDiagnosisHistory` /
  `LearningDiagnosisHistoryRepository`) — one row per diagnosis ever
  produced, holding the ten headline classifications and the confidence
  breakdown. Backs `GET /history/{studentId}` and the aggregate queries
  behind `GET /statistics`.
- **Diagnosis Audit** (`LearningDiagnosisAudit` /
  `LearningDiagnosisAuditRepository`) — a separate trust/reliability
  trail: source reliability, classification consistency, and finding
  counts (including critical ones). Kept apart from History because "what
  did the diagnosis say" and "how much should I trust it" are different
  questions that a caller may want to ask independently.
- **Diagnosis Metrics** (`LearningDiagnosisMetrics`) — live, in-process
  counters (call volume, average latency, reliability rate, per-style
  distribution) that reset on restart, distinct from the durable
  aggregates `LearningDiagnosisStatistics` computes from History.

A durable diagnosis trail lets a teacher dashboard show a student's
diagnosis trend over time, lets Chapter 9D or a future auditor ask "what
was this diagnosis's confidence and why," and lets operators monitor
diagnosis throughput/reliability without touching student data at all.

## 6. Architecture Diagram

```
                 ┌────────────────────────────┐
                 │   Chapter 9B: ReasoningResult│
                 └──────────────┬─────────────┘
                                │  (sole input, read-only)
                                ▼
                 ┌────────────────────────────┐
                 │   LearningDiagnosisEngine   │
                 │  (coordinates the pipeline) │
                 └──────────────┬─────────────┘
                                │
              extract           │           assemble
        ┌───────────────────────┼───────────────────────┐
        ▼                                                ▼
┌───────────────────┐   analyze   ┌──────────────────┐  ┌────────────────────┐
│LearningDiagnosis   │────────────▶│LearningDiagnosis │  │LearningDiagnosis   │
│Context (from Result)│           │Analyzer          │─▶│Factory             │
└───────────────────┘             │(classification)  │  │(confidence/summary/│
                                   └──────────────────┘  │ explanation)       │
                                                          └──────────┬─────────┘
                                                                     ▼
                                                     ┌─────────────────────────┐
                                                     │  LearningDiagnosisResult │
                                                     │          STOP            │
                                                     └──────────┬──────────────┘
                                                                │
                        ┌───────────────────────────────────────┼───────────────────────────┐
                        ▼                                       ▼                            ▼
              LearningDiagnosisService            LearningDiagnosisHistoryService   LearningDiagnosisAuditService
              (orchestrates persistence,           (History table)                   (Audit table)
               metrics, events)                            │                                │
                        │                                  ▼                                ▼
                        ▼                          LearningDiagnosisHistoryRepository  LearningDiagnosisAuditRepository
              LearningDiagnosisMetrics
              LearningDiagnosisEventPublisher
              (Started/Completed/Stored/Audited/Failed)
```

`LearningDiagnosisController` sits in front of all of this: `POST
/analyze` looks up the student's latest `DecisionContext`, runs it
through the real `ReasoningService` to obtain a fresh `ReasoningResult`,
and hands that to `LearningDiagnosisService`. The four read endpoints are
thin pass-throughs to the History/Audit/Metrics services.

## 7. Sequence Diagram — `POST /api/v1/diagnosis/analyze`

```
Client          Controller      DecisionContext   ReasoningService  DiagnosisService  Engine   Analyzer/Factory  History/Audit/Metrics  EventPublisher
  │                 │                Service            │                │             │             │                  │                  │
  │ POST /analyze   │                                   │                │             │             │                  │                  │
  ├────────────────▶│                                   │                │             │             │                  │                  │
  │                 │ latestContextForStudent(studentId) │                │             │             │                  │                  │
  │                 ├──────────────────────────────────▶│                │             │             │                  │                  │
  │                 │◀──────────────────────────────────┤                │             │             │                  │                  │
  │                 │        (404 if empty — return here)                │             │             │                  │                  │
  │                 │ analyze(context)                                   │             │             │                  │                  │
  │                 ├────────────────────────────────────────────────────▶             │             │                  │                  │
  │                 │◀──────────────────────── ReasoningResult ──────────┤             │             │                  │                  │
  │                 │ diagnose(reasoningResult)                                        │             │                  │                  │
  │                 ├──────────────────────────────────────────────────────────────────▶             │                  │                  │
  │                 │                                                                  │ publishStarted()               ├─────────────────▶│
  │                 │                                                                  │ diagnose(reasoningResult)      │                  │
  │                 │                                                                  ├────────────▶│                  │                  │
  │                 │                                                                  │              │ from(result) → context             │
  │                 │                                                                  │              │ analyze(context) → profile          │
  │                 │                                                                  │              │ build(context, profile) → result    │
  │                 │                                                                  │◀─────────────┤                  │                  │
  │                 │                                                                  │ recordDiagnosis(...)                               │
  │                 │                                                                  ├─────────────────────────────────▶                  │
  │                 │                                                                  │ publishCompleted()              ├─────────────────▶│
  │                 │                                                                  │ record(result) → history row                       │
  │                 │                                                                  ├─────────────────────────────────▶                  │
  │                 │                                                                  │ publishStored()                 ├─────────────────▶│
  │                 │                                                                  │ record(result) → audit row                         │
  │                 │                                                                  ├─────────────────────────────────▶                  │
  │                 │                                                                  │ publishAudited()                ├─────────────────▶│
  │                 │◀─────────────────────── LearningDiagnosisResult ─────────────────┤             │                  │                  │
  │                 │ toDto(result)                                                    │             │                  │                  │
  │                 │ (LearningDiagnosisMapper, not shown as a separate lane)          │              │                  │                  │
  │◀────────────────┤ 200 OK LearningDiagnosisDTO                                      │             │                  │                  │
```

On failure inside `engine.diagnose(...)`, `LearningDiagnosisService`
records the failure in `LearningDiagnosisMetrics`, publishes
`LearningDiagnosisFailedEvent`, and rethrows — it never swallows an
engine failure into a fabricated result.

## 8. Package Diagram

```
com.smart.tutor
├── diagnosis                          (Chapter 9C core — engine, analyzer, factory, DTOs)
│   ├── LearningDiagnosisEngine        → depends on Analyzer, Factory
│   ├── LearningDiagnosisAnalyzer      → depends on nothing (pure function)
│   ├── LearningDiagnosisFactory       → depends on decisioncontext.DecisionReason
│   ├── LearningDiagnosisContext       → depends on reasoning.ReasoningResult, reasoning.ReasoningProfile
│   ├── LearningDiagnosisProfile
│   ├── LearningDiagnosisResult
│   ├── LearningDiagnosisSummary
│   ├── LearningDiagnosisConfidence
│   ├── LearningDiagnosisExplanation   → depends on decisioncontext.DecisionReason
│   ├── LearningDiagnosisMapper        → depends on diagnosis.dto.LearningDiagnosisDTO
│   ├── LearningDiagnosisService       → depends on event.*, model.*, reasoning.ReasoningResult
│   ├── LearningDiagnosisHistoryService→ depends on model.LearningDiagnosisHistory, repository.LearningDiagnosisHistoryRepository
│   ├── LearningDiagnosisAuditService  → depends on model.LearningDiagnosisAudit, repository.LearningDiagnosisAuditRepository
│   ├── LearningDiagnosisMetrics
│   ├── LearningDiagnosisMetricsService→ depends on LearningDiagnosisHistoryService
│   ├── LearningDiagnosisStatistics
│   └── dto
│       ├── LearningDiagnosisDTO
│       └── LearningDiagnosisAnalyzeRequest
├── model                              (JPA entities — existing package, extended)
│   ├── LearningDiagnosisHistory
│   └── LearningDiagnosisAudit
├── repository                         (Spring Data repositories — existing package, extended)
│   ├── LearningDiagnosisHistoryRepository
│   └── LearningDiagnosisAuditRepository
├── event                              (existing package, extended)
│   ├── LearningDiagnosisEventPublisher
│   ├── LearningDiagnosisStartedEvent
│   ├── LearningDiagnosisCompletedEvent
│   ├── LearningDiagnosisStoredEvent
│   ├── LearningDiagnosisAuditedEvent
│   └── LearningDiagnosisFailedEvent
├── controller                         (existing package, extended)
│   └── LearningDiagnosisController    → depends on decisioncontext.DecisionContextService,
│                                          reasoning.ReasoningService, diagnosis.*
├── reasoning                          (Chapter 9B — read-only dependency, never modified)
└── decisioncontext                    (Chapter 9A — read-only dependency, never modified)
```

Dependencies only ever point *upward* through the chapter numbering
(9C → 9B → 9A). Nothing in `reasoning` or `decisioncontext` imports
anything from `diagnosis`.

## 9. Class Diagram (core `diagnosis` package)

```
┌────────────────────────────┐        ┌───────────────────────────┐
│    LearningDiagnosisEngine  │──uses─▶│  LearningDiagnosisAnalyzer │
│ + diagnose(ReasoningResult) │        │ + analyze(Context): Profile│
└──────────────┬──────────────┘        └───────────────────────────┘
               │ uses
               ▼
┌────────────────────────────┐
│   LearningDiagnosisFactory  │
│ + build(Context, Profile)   │
│   : LearningDiagnosisResult │
└──────────────┬──────────────┘
               │ produces
               ▼
┌──────────────────────────────────────────────────────────────┐
│                    LearningDiagnosisResult                    │
│ diagnosisId, studentId, sessionId, reasoningId                │
│ confidence: LearningDiagnosisConfidence                       │
│ learningStyle, knowledgeReadiness, learningFoundation,        │
│ retentionStatus, reasoningAbility, learningStability,         │
│ learningMomentum, motivation, cognitiveLoad                   │
│ teacherSummary: LearningDiagnosisSummary                      │
│ diagnosisExplanation: LearningDiagnosisExplanation             │
│ profile: LearningDiagnosisProfile   (full 10-axis detail)     │
│ timestamp                                                      │
└──────────────────────────────────────────────────────────────┘

┌────────────────────────────┐        ┌───────────────────────────┐
│  LearningDiagnosisContext   │◀──from─│      ReasoningResult       │
│ (read-only extraction)      │        │        (Chapter 9B)        │
└────────────────────────────┘        └───────────────────────────┘

┌────────────────────────────────────────────────────────────────┐
│                    LearningDiagnosisProfile                      │
│ learningStyle: LearningStyle (VISUAL/AUDITORY/READING/            │
│                 KINESTHETIC/CODE_ORIENTED/THEORY_ORIENTED)        │
│ learningFoundation: WEAK/MODERATE/STRONG                          │
│ knowledgeReadiness: LOW/MEDIUM/HIGH                                │
│ retentionStatus: POOR/AVERAGE/EXCELLENT                           │
│ reasoningAbility: WEAK/AVERAGE/STRONG                              │
│ confidenceLevel: LOW/MEDIUM/HIGH                                   │
│ motivationLevel: LOW/MEDIUM/HIGH                                   │
│ learningMomentum: DECLINING/STABLE/IMPROVING                       │
│ learningStability: UNSTABLE/MODERATE/STABLE                        │
│ cognitiveLoad: LOW/MEDIUM/HIGH                                     │
└────────────────────────────────────────────────────────────────┘

LearningDiagnosisService ──orchestrates──▶ LearningDiagnosisEngine
       │                                          │
       ├──▶ LearningDiagnosisHistoryService ──▶ LearningDiagnosisHistoryRepository ──▶ LearningDiagnosisHistory (entity)
       ├──▶ LearningDiagnosisAuditService   ──▶ LearningDiagnosisAuditRepository   ──▶ LearningDiagnosisAudit (entity)
       ├──▶ LearningDiagnosisMetrics
       └──▶ LearningDiagnosisEventPublisher ──▶ Started/Completed/Stored/Audited/Failed events

LearningDiagnosisController ──▶ LearningDiagnosisService, LearningDiagnosisMapper,
                                 LearningDiagnosisHistoryService, LearningDiagnosisAuditService,
                                 LearningDiagnosisMetricsService
```

## 10. How Chapter 9D will consume LearningDiagnosis

Chapter 9D (Strategy Selection Engine) will depend on
`LearningDiagnosisResult` exactly the way Chapter 9C depends on
`ReasoningResult` today:

- **Single input boundary.** 9D's entry point will accept only a
  `LearningDiagnosisResult` (most likely via a `LearningDiagnosisContext`-
  style extraction type of its own) — never a `ReasoningResult`,
  `DecisionContext`, or anything further back in the pipeline directly.
- **Reads labels, adds strategy.** 9D will read the ten categorical
  classifications (`learningStyle`, `learningFoundation`,
  `knowledgeReadiness`, `retentionStatus`, `reasoningAbility`,
  `learningStability`, `learningMomentum`, `motivation`,
  `cognitiveLoad`, plus `confidenceLevel` via
  `LearningDiagnosisResult#profile()`) as the *evidence* it selects a
  tutoring strategy from — it will not re-derive them, and it will not
  reach into `ReasoningResult` even though `LearningDiagnosisResult`
  carries the originating `reasoningId` for traceability.
- **Confidence-aware.** 9D can use
  `LearningDiagnosisConfidence#isReliable()` the same way this chapter
  uses `ReasoningConfidence#isReliable()` — to decide whether to act
  confidently on a diagnosis or to flag the resulting strategy as
  provisional.
- **Same STORE/EVENTS/API shape.** 9D is expected to follow this
  chapter's own pattern: a Strategy History table, a Strategy Audit
  table, Strategy Metrics, a Started/Completed/Stored/Audited/Failed
  event set, and a thin controller — all orchestrated by its own service
  layer, exactly mirroring `LearningDiagnosisService`.

This chapter's own boundary (`diagnose, never prescribe`) is what makes
that clean handoff possible: everything 9D needs to decide *what to do*
is already sitting on `LearningDiagnosisResult`, and nothing on it
tempts 9D to skip ahead and decide anything itself.

## 11. Quality & Testing Summary

- **Constructor injection** throughout; every `@Component`/`@Service`
  takes its collaborators via constructor, no field injection.
- **Repository Pattern** — `LearningDiagnosisHistoryRepository` /
  `LearningDiagnosisAuditRepository` are the only classes that talk to
  JPA directly.
- **Service Layer** — `LearningDiagnosisService` is the sole
  orchestrator; `LearningDiagnosisHistoryService` /
  `LearningDiagnosisAuditService` / `LearningDiagnosisMetricsService`
  each own one persistence/observability concern.
- **DTO Pattern** — `LearningDiagnosisDTO` /
  `LearningDiagnosisAnalyzeRequest` are the only types that cross the
  HTTP boundary; internal records (`LearningDiagnosisResult`, `Context`,
  `Profile`) never leak directly into a JSON response.
- **Mapper Pattern** — `LearningDiagnosisMapper` is the only class that
  flattens a `LearningDiagnosisResult` into a `LearningDiagnosisDTO`.
- **Factory Pattern** — `LearningDiagnosisFactory` is the only supported
  way to build a `LearningDiagnosisResult`.
- **Thread safety** — `LearningDiagnosisAnalyzer` and
  `LearningDiagnosisFactory` are stateless and side-effect-free;
  `LearningDiagnosisMetrics` uses `LongAdder`/`DoubleAdder` for safe
  concurrent updates.
- **Backward compatibility** — no file inside `reasoning`,
  `decisioncontext`, `model` (pre-existing entities), or `repository`
  (pre-existing repositories) was modified; every Chapter 9C file is
  additive.

Test coverage (`src/test/java/com/smart/tutor/diagnosis` and
`.../controller`):

| Test class | Covers |
|---|---|
| `LearningDiagnosisContextTest` | `LearningDiagnosisContext.from(ReasoningResult)` field-by-field extraction |
| `LearningDiagnosisAnalyzerTest` | All ten classification axes, tertile cutoffs, and the foundation/retention/motivation/learning-style heuristics |
| `LearningDiagnosisEngineTest` | Extract → analyze → assemble sequencing, both real and mocked collaborators |
| `LearningDiagnosisFactoryTest` | Confidence/summary/explanation assembly, finding codes, distinct diagnosis IDs |
| `LearningDiagnosisHistoryServiceTest` | History row mapping, ordered queries, statistics aggregation incl. null-average handling |
| `LearningDiagnosisAuditServiceTest` | Audit row mapping, critical/warning finding counts, ordered queries |
| `LearningDiagnosisMetricsTest` | Atomic counter accumulation and zero-sample-safe snapshot derivation |
| `LearningDiagnosisMetricsServiceTest` | Live-metrics vs. durable-statistics separation |
| `LearningDiagnosisControllerTest` | Controller routing/delegation with every collaborator mocked |
| `LearningDiagnosisControllerIT` | Full real-Spring-context lifecycle across all five REST endpoints |

## 12. What this chapter deliberately does NOT do

Per the chapter brief's own IMPORTANT section, none of the following
exist anywhere in this package, and none should be added without a new
chapter brief authorizing it:

- Strategy Selection
- Execution Planning
- Adaptive Tutor behavior
- Reinforcement Learning
- Any modification to Reasoning Engine, DecisionContext, or Prediction
  Engine

The output of this chapter is, and remains, only `LearningDiagnosisResult`.
