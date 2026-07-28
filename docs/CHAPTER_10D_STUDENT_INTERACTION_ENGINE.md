# Chapter 10D — Student Interaction Engine

**Status:** Implementation complete (Batch 1: package classes; Batch 2: controller, events, dto,
factory/mapper, `StudentResponse`/`StudentAnswer`; Batch 3: remaining tests, documentation — this
document). Awaiting approval before Chapter 10E (Feedback & Reflection Engine).

---

## 1. Why Student Interaction is separated from Lesson Delivery

The Lesson Delivery Engine (Chapter 10C) answers **"what is the educational payload for the step
the student is now on?"** — the objective, explanation, worked examples, and practice instructions
that make up one step's teaching material. It is a one-way, tutor-to-student channel: it never
reads anything the student typed back.

The Student Interaction Engine answers a different question: **"how did the student's response to
that payload actually go?"** — was it correct, how confident did they seem, how engaged were they,
did they even respond at all. This is a student-to-tutor channel, and it is deliberately the *only*
package in this codebase whose job is to grade and score one response.

Keeping these as two separate packages gives the architecture the same properties every prior
10-series split established:

1. **Independent evolution.** Lesson content can be rewritten constantly without touching a single
   `interaction` class, and grading/scoring logic can be tuned without touching a single `lesson`
   class.
2. **Single Responsibility at the package level.** `com.smart.tutor.lesson` owns *what the student
   is shown*. `com.smart.tutor.interaction` owns *what the student did with it* — its own
   `InteractionState`, distinct from `LessonState`, `ConversationState`, and `TutorState`.
3. **Replaceability.** A future non-tutoring consumer (an analytics export, or Chapter 10E's
   Feedback & Reflection Engine) can call `InteractionService` directly without ever loading the
   `lesson` package, and vice versa.
4. **A mechanical (not just documented) safety boundary.** See §2.

## 2. Why it only evaluates the current session

The chapter brief's IMPORTANT section is explicit and absolute: this engine must never update
`StudentLearningProfile`, never modify Memory, never modify the Knowledge Graph, never perform
Prediction or Reasoning, and never change tutoring strategy or adapt future lessons. It returns
**only** `InteractionResult`.

This is enforced structurally, not just documented:

- **No import path exists** from `com.smart.tutor.interaction` to `com.smart.tutor.reasoning`,
  `.diagnosis`, `.strategy`, `.planning`, `.execution`, `.prediction`, or any memory/knowledge-graph
  package. The only imports out of the package are `com.smart.tutor.adaptive.{TutorSession,
  TutorStatus}`, `com.smart.tutor.conversation.ConversationResponse`, and
  `com.smart.tutor.lesson.LessonContent` — exactly the brief's INPUT list, plus `TutorSessionService`
  as a read-only session lookup for the controller.
- **`InteractionAnalyzer` is a pure function.** Given an `InteractionContext`, it computes
  correctness, accuracy, confidence, engagement, participation, and completion from structural
  signals already on that context (response text, timing, attempt number, an optional
  self-reported confidence, an optional expected-answer comparison) — never from a call to
  Prediction, Reasoning, or Learning Diagnosis, and never from a query of "how has this student
  done historically."
- **`InteractionState` carries no strategy signal.** `consecutiveIncorrect()` exists purely as an
  observability value this chapter computes for itself from its own data; nothing in this package
  reads it to change behavior, and it is never handed to Strategy Selection.

## 3. Why permanent profile updates are deferred

`InteractionResult` is explicitly a same-session, same-response value: it describes what just
happened, stamped with a timestamp, and nothing more. Deciding whether a pattern of incorrect
answers should update the student's long-term mastery record, trigger a strategy change, or write
to Memory is a judgment call that requires aggregating *many* interactions with context this
chapter deliberately does not have (historical trend, other concepts, spaced-repetition timing).
Making that call here would collapse two different responsibilities into one class and violate the
brief's own locked-module boundary around `StudentLearningProfile`, Memory, and Strategy Selection.

Chapter 10E (Feedback & Reflection Engine) is the intended home for that aggregation step — see §9.

## 4. Architecture diagram

```
                         LessonContent
                              |
                              v
                       Student Response
             (StudentResponse / StudentAnswer)
                              |
                              v
                 +---------------------------+
                 | Student Interaction Engine |   com.smart.tutor.interaction
                 |  (pure coordinator)        |
                 +---------------------------+
                    |                   |
                    v                   v
            InteractionManager    InteractionAnalyzer
          (control interaction     (grade correctness,
             flow, advance          confidence, engagement,
             InteractionState)      participation, completion)
                    |                   |
                    +--------+----------+
                             v
                       InteractionFactory
                    (assemble InteractionResult)
                             |
                             v
                       InteractionResult
                             |
                             v
                       Adaptive Tutor Core
                     (Chapter 10E consumer:
                  Feedback & Reflection Engine)
```

`InteractionService` wraps `StudentInteractionEngine` with the same persistence/metrics shell
`LessonDeliveryService` wraps `LessonDeliveryEngine` with — a live `InteractionState` map keyed by
`tutorSessionId`, an `InteractionHistory` row per evaluated response, and `InteractionMetrics`
counters.

## 5. Sequence diagram — one `POST /api/v1/interaction/respond` call

```
Client    InteractionController  TutorSessionService  InteractionService  StudentInteractionEngine  InteractionManager  InteractionAnalyzer  InteractionHistoryService
  |  POST /respond      |                |                     |                    |                       |                   |                    |
  |-------------------->|                |                     |                    |                       |                   |                    |
  |                     |--current(id)-->|                     |                    |                       |                   |                    |
  |                     |<--TutorSession-|                     |                    |                       |                   |                    |
  |                     |--from(session, StudentResponse)------|  InteractionContext                        |                   |                    |
  |                     |--respond(context)------------------->|                    |                       |                   |                    |
  |                     |                |                     |--evaluate(ctx)---->|                       |                   |                    |
  |                     |                |                     |                    |--process(ctx)-------->|                   |                    |
  |                     |                |                     |                    |                       |--analyze(ctx)---->|                    |
  |                     |                |                     |                    |                       |<--Evaluation------|                    |
  |                     |                |                     |                    |<--InteractionDecision-|                   |                    |
  |                     |                |                     |<--Outcome(state, evaluation, summary)------|                   |                    |
  |                     |                |                     |--record(id, ctx, eval, state, result)------------------------------------------->|
  |                     |                |                     |--recordInteractionEvaluated() [InteractionMetrics]                                 |
  |                     |<--InteractionResult-------------------|                    |                       |                   |                    |
  |                     |--toDto(result)>| InteractionMapper    |                    |                       |                   |                    |
  |<--200 InteractionDTO|                |                     |                    |                       |                   |                    |
```

## 6. Package diagram

```
com.smart.tutor.interaction              com.smart.tutor.interaction.dto
├── StudentInteractionEngine             ├── InteractionDTO
├── InteractionService                   ├── InteractionRespondRequest
├── InteractionManager                   └── InteractionEvaluateRequest
├── InteractionAnalyzer
├── InteractionContext                   com.smart.tutor.model  (deviation, see §7)
├── InteractionState                     ├── InteractionHistory
├── InteractionResult                    └── InteractionAudit
├── InteractionEvaluation (+ CorrectnessLevel enum)
├── InteractionScore (+ ScoreBand enum)  com.smart.tutor.repository  (deviation, see §7)
├── InteractionConfidence (+ ConfidenceLevel/Source enums)  ├── InteractionHistoryRepository
├── InteractionSummary                                      └── InteractionAuditRepository
├── InteractionExplanation
├── InteractionFactory                   com.smart.tutor.controller
├── InteractionMapper                    └── InteractionController
├── StudentResponse
└── StudentAnswer                        com.smart.tutor.event
                                          ├── StudentInteractionStartedEvent
                                          ├── StudentResponseReceivedEvent
                                          ├── InteractionEvaluatedEvent
                                          ├── InteractionStoredEvent
                                          ├── InteractionCompletedEvent
                                          └── InteractionEventPublisher
```

## 7. Deliberate deviations from the brief's flat CREATE PACKAGE layout

`InteractionHistory` and `InteractionAudit` are JPA entities placed in `com.smart.tutor.model`
(with their repositories in `com.smart.tutor.repository`) rather than the flat `interaction/`
layout the brief's CREATE PACKAGE section lists — the same deliberate, documented deviation every
prior 10-series chapter made for its own history/audit entities, so every JPA entity in the
codebase lives in one consistent place. `InteractionDTO` and its two request records live in
`com.smart.tutor.interaction.dto`, mirroring `LessonDTO`'s placement in `com.smart.tutor.lesson.dto`
and `ConversationDTO`'s in `com.smart.tutor.conversation.dto`.

`InteractionAuditService` — the service that would write an `InteractionAudit` row once an
interaction track reaches `InteractionState.InteractionPhase#COMPLETED` — remains a forward
dependency not included in this chapter's three batches, mirroring how `LessonAuditService` was
itself a forward dependency of Chapter 10C until a later revision. `InteractionAudit` and
`InteractionAuditRepository` are otherwise complete and are exercised directly against a real
JPA context in `InteractionAuditRepositoryTest`, ready for that service to be built against.

## 8. Interaction flow diagram — one response's EVALUATE decision path

```
TutorStatus terminal AND skipped? ───────────────────────► carry-over: move InteractionState to
        │ no                                                 COMPLETED, no new evaluation
        ▼
response blank or explicitly skipped? ───────────────────► CorrectnessLevel.SKIPPED
        │ no                                                 (engagement/participation/completion = 0)
        ▼
no expectedAnswer supplied? ──────────────────────────────► CorrectnessLevel.PARTIAL
        │ no                                                 (open-ended, attempted, ungraded)
        ▼
responseText equalsIgnoreCase(expectedAnswer)? ─┬── yes ──► CorrectnessLevel.CORRECT
                                                 └── no ───► CorrectnessLevel.INCORRECT

confidence:  selfReportedConfidence present? ── yes ──► InteractionConfidence.selfReported(value)
                                                no  ──► InteractionConfidence.inferred(
                                                          timing component + correctness component)

overallScore = accuracy*0.40 + confidence*0.15 + engagement*0.15
             + participation*0.15 + completion*0.15
```

**Design assumption flagged for verification:** correctness comparison is plain case-insensitive
string equality, not fuzzy or semantic matching (see `InteractionAnalyzer`'s own class docs); the
overall-score weights above are this chapter's own documented default, pending verification against
real interaction data.

## 9. How Chapter 10E (Feedback & Reflection Engine) will consume InteractionResult

Chapter 10E is expected to sit directly downstream of this chapter:

- **Read-only consumption.** Chapter 10E will call `InteractionService#respond` /
  `InteractionService#evaluate` (or the `InteractionController` endpoints) to obtain an
  `InteractionResult` for the student's most recent response, exactly as this chapter reads a
  `LessonContent` without ever mutating the Lesson Delivery Engine's own state.
- **No new import path into `interaction`.** Chapter 10E should depend on `InteractionResult`,
  `InteractionDTO`, and `InteractionService`'s public methods only — never on `InteractionManager`,
  `InteractionAnalyzer`, or any other internal collaborator, mirroring how this chapter itself
  depends only on `LessonDeliveryService`'s public surface.
- **Aggregation stays out of this package.** `InteractionResult` and `InteractionHistory` carry
  every per-response signal Chapter 10E needs (score, correctness, confidence, engagement,
  participation, completion, consecutive-incorrect count via `InteractionState`) but this chapter
  never aggregates across responses into a trend, a mastery adjustment, or a strategy signal —
  that aggregation, and any resulting write to `StudentLearningProfile`, Memory, or Strategy
  Selection, belongs entirely to Chapter 10E's own domain.
- **Events are the async integration point.** `InteractionEventPublisher` (this chapter's second
  batch) is ready to be wired into `InteractionService` as a reviewed follow-up change; Chapter 10E
  can subscribe to `InteractionEvaluatedEvent` / `InteractionCompletedEvent` rather than polling,
  once that wiring lands.

---

*All three batches of Chapter 10D are now complete: 25 core classes, the controller, 5 events, 9
test categories (Engine, Analyzer, Evaluation, Manager, History, Audit, Metrics, Controller,
Integration), and this documentation. Awaiting approval before beginning Chapter 10E (Feedback &
Reflection Engine).*
