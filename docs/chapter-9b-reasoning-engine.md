# Chapter 9B — AI Reasoning Engine

Status: **complete**, awaiting approval before Chapter 9C (Learning Diagnosis Engine).

## 1. Why the Reasoning Engine is a separate module

Chapter 9A's `DecisionContext` already gathers everything the system knows about a
student at a moment in time — prediction, explanation, learning profile, memory,
knowledge graph, behavior timeline, feature summary. But a `DecisionContext` is just
*data*. Nothing in Chapter 9A asks "what does all of this actually mean for this
student, right now?"

That question — and only that question — is Chapter 9B's job. It is kept as its own
module, rather than folded into `DecisionContext` or into whatever eventually chooses a
teaching strategy, for three reasons:

1. **Single Responsibility.** `DecisionContext` collects and validates raw signals.
   Reasoning interprets them. Strategy selection (Chapter 9C+) will act on that
   interpretation. Each of those is a different reason to change, and each stays
   independently testable only if they stay separate classes.
2. **One-way dependency chain.** Chapter 9C will depend on `ReasoningResult` the exact
   same way this chapter depends on `DecisionContext`: each stage reasons over the
   *finished output* of the stage before it, never reaches backward past it. That
   invariant only holds if Reasoning doesn't also reach backward into Chapter 9A's
   internals.
3. **Auditability.** Because Reasoning has a clean input (`DecisionContext`) and a clean
   output (`ReasoningResult`), every reasoning result is independently reproducible and
   independently storable (`ReasoningHistory`, `ReasoningAudit`) without needing to
   re-run or re-fetch anything from Chapter 9A.

## 2. Why it consumes only `DecisionContext`

`ReasoningEngine`'s constructor only accepts a `ReasoningAnalyzer` and a
`ReasoningFactory` — there is no repository, no Prediction/Explainability/Memory/
Knowledge-Graph/Learning-Profile client wired into this chapter anywhere. The single
entry point, `ReasoningEngine#reason(DecisionContext)`, immediately narrows that
`DecisionContext` down to a `ReasoningContext` (a flat, read-only copy of exactly the
fields this chapter needs) and never touches the original `DecisionContext` object graph
again.

This matters for two reasons:

- **It's the chapter brief's explicit constraint** ("Never query Prediction Engine,
  Explainability Engine, Memory, Knowledge Graph, Learning Profile directly. Everything
  comes from DecisionContext.").
- **It keeps Chapter 9A frozen.** Since Reasoning never imports a Chapter 9A repository
  or service class (only the already-built `DecisionContext` value object), Chapter 9A's
  internals can keep evolving without Chapter 9B needing to change, and vice versa.

## 3. Why it does not make decisions or select strategies

Every value `ReasoningProfile` produces is a *reading* — a 0.0–1.0 score or a
categorical state label — never an instruction. There is no `recommendedAction`,
`nextStrategy`, or `plan` field anywhere in this package, and the chapter brief is
explicit that there shouldn't be. Concretely:

- `ReasoningAnalyzer` computes readings like `learningStability`, `cognitiveReadiness`,
  `learningMomentum` — all descriptive.
- `ReasoningFactory` only assembles a confidence score, a human-readable summary, and an
  itemized explanation *around* those readings — it doesn't add new judgment about what
  to do next.
- `ReasoningExplanation` reuses Chapter 9A's `DecisionReason` (code + message +
  severity), which is deliberately the same "state a fact, don't prescribe an action"
  shape Chapter 9A already uses for its own validation findings.

Put differently: Reasoning answers "is this student struggling," never "therefore give
them an easier problem." That second question belongs entirely to a later chapter.

## 4. High-level architecture

```mermaid
flowchart TB
    DC["DecisionContext<br/>(Chapter 9A output)"]
    RC["ReasoningContext<br/>(flat extraction)"]
    RA["ReasoningAnalyzer<br/>(pure scoring)"]
    RP["ReasoningProfile<br/>(12 cognitive-state readings)"]
    RF["ReasoningFactory<br/>(confidence + summary + explanation)"]
    RR["ReasoningResult<br/>(the ONE output of this chapter)"]
    STOP(["STOP<br/>(Chapter 9C picks up from here)"])

    DC -->|"ReasoningContext.from(context)"| RC
    RC -->|"analyzer.analyze(rc)"| RA
    RA --> RP
    RC -->|"factory.build(rc, profile)"| RF
    RP --> RF
    RF --> RR
    RR --> STOP

    subgraph Persistence & Observability
        RS["ReasoningService<br/>(orchestrator)"]
        HIST["ReasoningHistory<br/>(every result, durable)"]
        AUD["ReasoningAudit<br/>(confidence/trust trail)"]
        MET["ReasoningMetrics<br/>(live counters)"]
        EVT["ReasoningEventPublisher<br/>(Started/Completed/Stored/Audited/Failed)"]
    end

    RR --> RS
    RS --> HIST
    RS --> AUD
    RS --> MET
    RS --> EVT
```

`ReasoningEngine` itself only does the top row (`DecisionContext -> ReasoningContext ->
ReasoningProfile -> ReasoningResult -> STOP`), exactly as the chapter brief's own
architecture diagram specifies. `ReasoningService` is the orchestrator around it that
adds persistence, metrics, and events — a second, separate concern, the same split
`DecisionContextService` uses for Chapter 9A.

## 5. Sequence diagram — `POST /api/v1/reasoning/analyze`

```mermaid
sequenceDiagram
    actor Caller
    participant Ctrl as ReasoningController
    participant DCS as DecisionContextService
    participant Svc as ReasoningService
    participant Eng as ReasoningEngine
    participant Analyzer as ReasoningAnalyzer
    participant Factory as ReasoningFactory
    participant Hist as ReasoningHistoryService
    participant Audit as ReasoningAuditService
    participant Metrics as ReasoningMetrics
    participant Events as ReasoningEventPublisher
    participant Mapper as ReasoningMapper

    Caller->>Ctrl: POST /analyze {studentId}
    Ctrl->>DCS: latestContextForStudent(studentId)
    DCS-->>Ctrl: Optional<DecisionContext>
    alt context present
        Ctrl->>Svc: analyze(context)
        Svc->>Events: publishReasoningStarted(...)
        Svc->>Eng: reason(context)
        Eng->>Eng: ReasoningContext.from(context)
        Eng->>Analyzer: analyze(reasoningContext)
        Analyzer-->>Eng: ReasoningProfile
        Eng->>Factory: build(reasoningContext, profile)
        Factory-->>Eng: ReasoningResult
        Eng-->>Svc: ReasoningResult
        Svc->>Metrics: recordAnalysis(...)
        Svc->>Events: publishReasoningCompleted(...)
        Svc->>Hist: record(result)
        Hist-->>Svc: ReasoningHistory row
        Svc->>Events: publishReasoningStored(...)
        Svc->>Audit: record(result)
        Audit-->>Svc: ReasoningAudit row
        Svc->>Events: publishReasoningAudited(...)
        Svc-->>Ctrl: ReasoningResult
        Ctrl->>Mapper: toDto(result)
        Mapper-->>Ctrl: ReasoningDTO
        Ctrl-->>Caller: 200 OK ReasoningDTO
    else no context
        Ctrl-->>Caller: 404 Not Found
    end
```

On a failure inside `ReasoningEngine#reason`, `ReasoningService` records the failure in
`ReasoningMetrics`, publishes `ReasoningFailedEvent`, and rethrows — it never fabricates
a result, and history/audit rows are only ever written for a result that actually
completed.

## 6. Package diagram

```mermaid
flowchart LR
    subgraph reasoning["com.smart.tutor.reasoning"]
        Engine[ReasoningEngine]
        Analyzer[ReasoningAnalyzer]
        Factory[ReasoningFactory]
        Context[ReasoningContext]
        Profile[ReasoningProfile]
        Confidence[ReasoningConfidence]
        Summary[ReasoningSummary]
        Explanation[ReasoningExplanation]
        Result[ReasoningResult]
        Service[ReasoningService]
        HistSvc[ReasoningHistoryService]
        AuditSvc[ReasoningAuditService]
        Metrics[ReasoningMetrics]
        MetricsSvc[ReasoningMetricsService]
        Statistics[ReasoningStatistics]
        Mapper[ReasoningMapper]
        subgraph dto["reasoning.dto"]
            DTO[ReasoningDTO]
            Req[ReasoningAnalyzeRequest]
        end
    end

    subgraph model["com.smart.tutor.model"]
        HistModel[ReasoningHistory]
        AuditModel[ReasoningAudit]
    end

    subgraph repo["com.smart.tutor.repository"]
        HistRepo[ReasoningHistoryRepository]
        AuditRepo[ReasoningAuditRepository]
    end

    subgraph event["com.smart.tutor.event"]
        Events[ReasoningEventPublisher +<br/>Started/Completed/Stored/Audited/Failed]
    end

    subgraph decisioncontext["com.smart.tutor.decisioncontext (Chapter 9A, read-only dependency)"]
        DC[DecisionContext]
        DR[DecisionReason]
    end

    subgraph controller["com.smart.tutor.controller"]
        Ctrl[ReasoningController]
    end

    Ctrl --> decisioncontext
    Ctrl --> Service
    Ctrl --> Mapper
    Ctrl --> HistSvc
    Ctrl --> AuditSvc
    Ctrl --> MetricsSvc

    Engine --> Analyzer
    Engine --> Factory
    Context --> DC
    Explanation --> DR
    Service --> Engine
    Service --> HistSvc
    Service --> AuditSvc
    Service --> Metrics
    Service --> Events
    HistSvc --> HistModel
    HistSvc --> HistRepo
    AuditSvc --> AuditModel
    AuditSvc --> AuditRepo
    MetricsSvc --> Metrics
    MetricsSvc --> HistSvc
    Mapper --> DTO
```

Note the one-directional arrow from `reasoning` into `decisioncontext` — nothing in
`decisioncontext` depends on anything in `reasoning`, which is what keeps Chapter 9A
untouched.

## 7. Class diagram — core reasoning types

```mermaid
classDiagram
    class ReasoningContext {
        <<record>>
        +String contextId
        +Long studentId
        +Long sessionId
        +Double masteryScore
        +Double predictionConfidence
        +boolean hasExplanation
        +boolean hasLearningProfile
        +Double retentionScore
        +Double hintDependency
        +Double masteryTrend
        +Double consistencyScore
        +boolean hasMemoryContext
        +boolean knowledgeGraphPresent
        +boolean prerequisitesSatisfied
        +from(DecisionContext) ReasoningContext
    }

    class ReasoningProfile {
        <<record>>
        +LearningState currentLearningState
        +double learningStability
        +double learningConsistency
        +double reasoningStability
        +double confidenceStability
        +double knowledgeReadiness
        +double cognitiveReadiness
        +double learningMomentum
        +double attentionQuality
        +double memoryUtilization
        +double currentCognitiveLoad
        +double conceptReadiness
        +MemoryStatus memoryStatus
    }

    class LearningState {
        <<enumeration>>
        EARLY_STAGE
        IMPROVING
        STABLE
        DECLINING
        STRUGGLING
    }

    class MemoryStatus {
        <<enumeration>>
        UNKNOWN
        WEAK
        MODERATE
        STRONG
    }

    class ReasoningConfidence {
        <<record>>
        +double overall
        +double dataCompleteness
        +double signalConsistency
        +double predictionReliability
        +isReliable() boolean
    }

    class ReasoningSummary {
        <<record>>
        +String headline
        +List~String~ highlights
    }

    class ReasoningExplanation {
        <<record>>
        +List~DecisionReason~ findings
    }

    class ReasoningResult {
        <<record>>
        +String reasoningId
        +Long studentId
        +Long sessionId
        +String contextId
        +ReasoningSummary summary
        +ReasoningConfidence confidence
        +LearningState currentLearningState
        +double learningStability
        +double knowledgeReadiness
        +double cognitiveReadiness
        +MemoryStatus memoryStatus
        +ReasoningExplanation explanation
        +ReasoningProfile profile
        +LocalDateTime timestamp
    }

    class ReasoningEngine {
        -ReasoningAnalyzer analyzer
        -ReasoningFactory factory
        +reason(DecisionContext) ReasoningResult
    }

    class ReasoningAnalyzer {
        +analyze(ReasoningContext) ReasoningProfile
    }

    class ReasoningFactory {
        +build(ReasoningContext, ReasoningProfile) ReasoningResult
    }

    ReasoningEngine ..> ReasoningAnalyzer : uses
    ReasoningEngine ..> ReasoningFactory : uses
    ReasoningAnalyzer ..> ReasoningContext : reads
    ReasoningAnalyzer ..> ReasoningProfile : produces
    ReasoningFactory ..> ReasoningContext : reads
    ReasoningFactory ..> ReasoningProfile : reads
    ReasoningFactory ..> ReasoningResult : produces
    ReasoningResult *-- ReasoningSummary
    ReasoningResult *-- ReasoningConfidence
    ReasoningResult *-- ReasoningExplanation
    ReasoningResult *-- ReasoningProfile
    ReasoningProfile *-- LearningState
    ReasoningProfile *-- MemoryStatus
```

## 8. API surface (this chapter)

| Method | Path | Behavior |
|---|---|---|
| `POST` | `/api/v1/reasoning/analyze` | Reasons over the student's latest `DecisionContext`; 404 if none exists yet. |
| `GET` | `/api/v1/reasoning/history/{studentId}` | Reasoning History rows for a student, most recent first. Empty list if none. |
| `GET` | `/api/v1/reasoning/metrics` | Live, in-process counters (resets on restart). |
| `GET` | `/api/v1/reasoning/statistics` | Durable aggregates over all Reasoning History ever written. |
| `GET` | `/api/v1/reasoning/audit` | Recent Reasoning Audit rows, optionally filtered by `studentId` or `sessionId`. |

## 9. How Chapter 9C (Learning Diagnosis Engine) will consume `ReasoningResult`

Chapter 9C's sole input will be `ReasoningResult` — the same one-way relationship this
chapter has with `DecisionContext`. Concretely, Chapter 9C is expected to:

1. **Read, never recompute.** Chapter 9C should treat `currentLearningState`,
   `learningStability`, `knowledgeReadiness`, `cognitiveReadiness`, `memoryStatus`, and
   the full `ReasoningProfile` (the twelve fine-grained readings) as already-settled
   facts about the student's cognitive state. It should not re-derive any of them from
   `DecisionContext` directly — if a reading looks wrong, that's a Chapter 9B bug to fix
   in `ReasoningAnalyzer`/`ReasoningFactory`, not something for Chapter 9C to route
   around.
2. **Use `ReasoningConfidence` as a trust gate.** `ReasoningConfidence#isReliable()`
   (threshold 0.6) is the signal Chapter 9C should check before acting on a
   `ReasoningResult` with any weight — a diagnosis built on top of an unreliable
   reasoning result should itself be flagged as low-confidence, or fall back to a more
   conservative diagnosis path.
3. **Use `ReasoningExplanation` for traceability.** Every diagnosis Chapter 9C produces
   should be able to point back to the specific `DecisionReason` findings in
   `ReasoningResult#explanation()` that justified it — the same "state the why, keep it
   inspectable" convention this chapter inherited from Chapter 9A's own
   `DecisionReason` usage.
4. **Never reach past `ReasoningResult`.** Just as this chapter never queries Prediction/
   Explainability/Memory/Knowledge-Graph/Learning-Profile directly, Chapter 9C should
   never query `DecisionContext`, `ReasoningContext`, `ReasoningAnalyzer`, or
   `ReasoningFactory` directly — only `ReasoningResult` (and, if it needs a *trend* over
   multiple past reasoning results, `ReasoningHistoryService`'s read methods, which are
   already public and durable).
5. **What Chapter 9C must NOT do (still true today):** implement Learning Diagnosis
   itself is Chapter 9C's *actual* job, so this list is about what stays out of Chapter
   9C too — no Strategy Selection, no Execution Planning, no Adaptive Tutor logic.
   Chapter 9C answers "given this reasoning, what is the specific learning gap or
   diagnosis," and stops there, the same way this chapter stops at "what does this
   context mean."

## 10. Testing summary

| Test class | Covers |
|---|---|
| `ReasoningAnalyzerTest` *(pre-existing)* | Analyzer scoring rules per input combination. |
| `ReasoningContextTest` *(pre-existing)* | Extraction from a real `DecisionContext`. |
| `ReasoningEngineTest` | Engine sequencing (extract → analyze → assemble), delegation-only behavior, real end-to-end wiring. |
| `ReasoningFactoryTest` | Confidence/summary/explanation assembly, findings generation. |
| `ReasoningHistoryServiceTest` | History row mapping, `statistics()` aggregation incl. empty/null-average edge cases. |
| `ReasoningAuditServiceTest` | Audit row mapping, critical/warning finding counts, reliability flag. |
| `ReasoningMetricsTest` | Atomic counters, snapshot math, zero-sample safety. |
| `ReasoningMetricsServiceTest` | Correct routing between live metrics vs. durable statistics. |
| `ReasoningControllerTest` | All five endpoints' routing/delegation, 404 handling, audit filter precedence. |
| `ReasoningControllerIT` | Full-stack integration test (real Spring context + H2): `/analyze` → `/history` → `/metrics` → `/statistics` → `/audit`, plus 404/empty-state paths. |
