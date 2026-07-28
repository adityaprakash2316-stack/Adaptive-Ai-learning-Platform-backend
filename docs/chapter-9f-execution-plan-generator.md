# Chapter 9F — Execution Plan Generator

## 1. Why Execution Plan Generation is separate from Execution Planning

Chapter 9E's Execution Planning Engine answers *what shape should this lesson take* — which
stages, in what order, with difficulty progressing how. That is a sequencing/structuring
problem over a `StrategyResult`, and its output (`PlanningBlueprint`) is a stable, replayable
description of a lesson's shape.

Chapter 9F answers a different question: *what concrete, executable tutoring actions does that
shape turn into* — step numbers, objectives, expected outcomes, estimated durations,
dependencies, and checkpoints an Adaptive Tutor can actually run through. Collapsing the two
would tie lesson-shape logic to step-execution-detail logic, so that changing one risks breaking
the other. Keeping them separate means:

- 9E can evolve its stage vocabulary, teaching styles, or blueprint shape without touching a
  single execution-step class.
- 9F can evolve its action mapping, checkpoint rules, or step metadata without touching planning
  logic.
- Each engine has one reason to change (Single Responsibility Principle) and is independently
  testable against a plain input (`PlanningBlueprint` in, `ExecutionPlan` out).

## 2. Why the generator consumes only `PlanningBlueprint`

The chapter brief's INPUT section is explicit: this engine receives *only* `PlanningBlueprint`
and must never call `DecisionContext`, Reasoning, Learning Diagnosis, Strategy Selection,
Prediction, Memory, or the Knowledge Graph directly. That boundary is enforced mechanically:

- `ExecutionContext.from(PlanningBlueprint)` is the *only* place in the `execution` package that
  touches a `PlanningBlueprint`. Every field the engine needs is copied out once, into an
  immutable record with no live reference back upstream — the same role `PlanningContext` played
  off `StrategyResult` in Chapter 9E.
- Every other class in the package — `ExecutionStepGenerator`, `ExecutionSequenceBuilder`,
  `ExecutionFactory`, `ExecutionPlanGenerator` — is built to take the blueprint (or values
  derived from it) directly, never anything further upstream. There is no code path by which one
  of these classes could reach into `DecisionContext` or `StrategyType` internals even by
  accident, because they never hold a reference to anything upstream in the first place.

This keeps the chapter's input contract a compile-time property of the code, not just a
convention: pulling in a new upstream dependency would require threading a new constructor
parameter and importing a type this chapter has no business depending on — a change that stands
out in review.

## 3. Why execution is deferred to the Adaptive Tutor

An `ExecutionPlan` describes *every tutoring action that should be performed* — its step
numbers, objectives, expected outcomes, durations, dependencies, and checkpoints. It does not:

- Talk to the student, run a session, or drive a chat turn.
- Generate any AI or conversational response.
- Adapt in real time to how a student is actually doing mid-lesson.

Those are the responsibilities of Chapter 10A's Adaptive Tutor Core, which is a fundamentally
different concern (live interaction, real-time adaptation) with different failure modes (a bad
`ExecutionPlan` is a generation bug; a bad tutoring response is an execution bug). Keeping them
separate means the `ExecutionPlan` this chapter produces is a stable, inspectable artifact — a
plain, self-contained description of what should happen, not how it will actually unfold with a
real student.

`ExecutionPlanGenerator.generate(...)` is deterministic and reproducible (bar the newly
generated `executionPlanId`/`generatedAt`): given the same `PlanningBlueprint`, the same ordered
steps and checkpoints come out every time, so the plan can be persisted, replayed, or diffed as
pure data.

## 4. Why execution steps are ordered

`ExecutionStepGenerator` maps each `PlanningStep` onto an `ExecutionAction` independently, in
whatever order the source `PlanningSequence` happens to list them, and always appends a trailing
`SESSION_COMPLETION` step (plus a `CONFIDENCE_CHECK` step immediately after any
`MINI_ASSESSMENT`, when one isn't already present). That raw list is not guaranteed to already
be in a sound teaching order.

`ExecutionSequenceBuilder.order(...)` is the single place responsible for fixing that: it
stable-sorts every step by its `ExecutionStage` declaration order (`OPENING` → `INSTRUCTION` →
`PRACTICE` → `ASSESSMENT` → `CLOSING`), then renumbers the list `1..n` and rewires every
dependency into a strictly linear chain against the new numbering. Separating *what actions
exist* (`ExecutionStepGenerator`) from *what order they run in* (`ExecutionSequenceBuilder`) means
either can change independently — a new `ExecutionAction` mapping doesn't require touching
ordering logic, and a new stage-ordering rule doesn't require touching the action mapping.

## 5. Why checkpoints are included

Not every execution step is worth pausing at — most are pure delivery (introduce a concept, show
an example, run a practice round). But some steps are evaluative: they tell the tutor something
about the student that later steps may need to react to (`KNOWLEDGE_CHECK`, `MINI_ASSESSMENT`).
`ExecutionSequenceBuilder.checkpoints(...)` extracts exactly those steps, in order, as a distinct
`ExecutionCheckpoint` list separate from the step sequence itself.

This gives the downstream Adaptive Tutor a fast, explicit answer to "where are the evaluation
points in this plan" without having to re-scan every step and re-derive which ones are
evaluative — that classification is decided once, here, and carried as data.

## 6. Architecture diagram

```
                     ┌───────────────────────┐
                     │   PlanningBlueprint    │   (Chapter 9E output — not modified)
                     └───────────┬────────────┘
                                 │
                                 ▼
                     ┌───────────────────────┐
                     │  ExecutionContext.from │   (the ONE extraction boundary)
                     └───────────┬────────────┘
                                 │
                                 ▼
                  ┌──────────────────────────────┐
                  │     ExecutionPlanGenerator     │   (coordinator, stateless)
                  └───────┬──────────┬─────────────┘
                          │          │
             ┌────────────┘          └────────────┐
             ▼                                     ▼
   ┌───────────────────────┐           ┌───────────────────────┐
   │ ExecutionStepGenerator │──steps──▶│ ExecutionSequenceBuilder │
   └───────────────────────┘           └───────────┬─────────────┘
                                                     │ ordered steps + checkpoints
                                                     ▼
                                          ┌────────────────────┐
                                          │  ExecutionValidation │
                                          └──────────┬──────────┘
                                                     │
                                                     ▼
                                          ┌────────────────────┐
                                          │   ExecutionFactory   │
                                          └──────────┬──────────┘
                                                     │
                                                     ▼
                                          ┌────────────────────┐
                                          │    ExecutionPlan     │  ◀── STOP (chapter output)
                                          └──────────┬──────────┘
                                                     │
                          ┌──────────────────────────┼──────────────────────────┐
                          ▼                          ▼                          ▼
              ┌──────────────────┐      ┌──────────────────┐      ┌──────────────────┐
              │ ExecutionHistory-  │      │ ExecutionAudit-    │      │ ExecutionMetrics / │
              │ Service (persist)  │      │ Service (audit)    │      │ MetricsService      │
              └──────────────────┘      └──────────────────┘      └──────────────────┘
```

`ExecutionPlanService` wraps `ExecutionPlanGenerator` with the persistence/audit/metrics/event
orchestration shown above; the generator itself stays pure.

## 7. Sequence diagram

```
Caller          ExecutionController   ExecutionPlanService   ExecutionPlanGenerator   ExecutionStepGenerator   ExecutionSequenceBuilder   ExecutionValidation   ExecutionFactory   HistoryService   EventPublisher
  │ POST /generate      │                     │                        │                         │                          │                    │                  │                 │
  │─────────────────────▶                     │                        │                         │                          │                    │                  │                 │
  │                     │──toPlanningBlueprint()▶                     │                        │                         │                          │                    │                  │                 │
  │                     │                     │──publishStarted──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────▶│
  │                     │                     │──generate(blueprint)──▶│                         │                          │                    │                  │                 │
  │                     │                     │                        │──generate(blueprint)────▶│                          │                    │                  │                 │
  │                     │                     │                        │◀───────raw steps────────│                          │                    │                  │                 │
  │                     │                     │                        │──order(rawSteps)─────────────────────────────────▶│                    │                  │                 │
  │                     │                     │                        │◀───────ordered steps─────────────────────────────│                    │                  │                 │
  │                     │                     │                        │──checkpoints(ordered)────────────────────────────▶│                    │                  │                 │
  │                     │                     │                        │◀───────checkpoints────────────────────────────────│                    │                  │                 │
  │                     │                     │                        │──validate(ordered)────────────────────────────────────────────────────▶│                  │                 │
  │                     │                     │                        │◀───────ExecutionValidation──────────────────────────────────────────────│                  │                 │
  │                     │                     │                        │──build(blueprint,steps,checkpoints,validation)───────────────────────────────────────────▶│                 │
  │                     │                     │                        │◀───────────────────ExecutionPlan─────────────────────────────────────────────────────────│                 │
  │                     │                     │◀───ExecutionPlan───────│                         │                          │                    │                  │                 │
  │                     │                     │──publishGenerated / publishValidated──────────────────────────────────────────────────────────────────────────────────────────────────▶│
  │                     │                     │──record(plan)─────────────────────────────────────────────────────────────────────────────────────────────────────▶│                 │
  │                     │                     │──publishStored──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────▶│
  │                     │                     │──publishAudited─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────▶│
  │                     │◀──ExecutionPlan─────│                        │                         │                          │                    │                  │                 │
  │                     │──toDto(plan)────────▶ (ExecutionMapper)      │                         │                          │                    │                  │                 │
  │◀──201 ExecutionDTO──│                     │                        │                         │                          │                    │                  │                 │
```

On any `RuntimeException` during generation, `ExecutionPlanService` records a generation-failure
metric, publishes `ExecutionPlanGenerationFailedEvent`, and rethrows — no partial `ExecutionPlan`
is ever returned to the caller.

## 8. Package diagram

```
com.smart.tutor.execution              — pure domain + orchestration (this chapter's core)
com.smart.tutor.execution.dto          — wire-level request/response shapes
com.smart.tutor.model                  — ExecutionHistory, ExecutionAudit (JPA entities)
com.smart.tutor.repository             — ExecutionHistoryRepository, ExecutionAuditRepository
com.smart.tutor.event                  — the 6 lifecycle events + ExecutionEventPublisher
com.smart.tutor.controller             — ExecutionController (HTTP boundary)

Dependency direction (allowed):
  controller → execution, execution.dto
  execution  → execution.dto, model, repository, event, (planning, decisioncontext — read-only, upstream)
  execution.dto, model, repository, event → (no dependency back into execution's engine classes)
```

## 9. Class diagram (core execution package)

```
ExecutionContext (record)
  ├─ from(PlanningBlueprint): ExecutionContext        [the one extraction boundary]

ExecutionPlanGenerator
  ├─ generate(PlanningBlueprint): ExecutionPlan
  ├─ uses: ExecutionStepGenerator, ExecutionSequenceBuilder, ExecutionFactory, ExecutionValidation

ExecutionStepGenerator
  ├─ generate(PlanningBlueprint): List<ExecutionStep>
  ├─ actionFor(PlanningStep.StageType): ExecutionAction

ExecutionSequenceBuilder
  ├─ order(List<ExecutionStep>): List<ExecutionStep>
  ├─ checkpoints(List<ExecutionStep>): List<ExecutionCheckpoint>

ExecutionValidation (record) ── valid, issues, stepCount
  ├─ validate(List<ExecutionStep>): ExecutionValidation

ExecutionFactory
  ├─ build(PlanningBlueprint, List<ExecutionStep>, List<ExecutionCheckpoint>, ExecutionValidation): ExecutionPlan
  ├─ produces: ExecutionConfidence, ExecutionExplanation, ExecutionSummary

ExecutionStep (record) ── stepNumber, action, stage, description, objective, expectedOutcome,
                           estimatedDurationMinutes, dependencies, priority
ExecutionAction (enum) ── the tutoring action vocabulary (INTRODUCTION, PRACTICE, ... SESSION_COMPLETION)
ExecutionStage (enum) ── OPENING, INSTRUCTION, PRACTICE, ASSESSMENT, CLOSING
ExecutionCheckpoint (record) ── stepNumber, type, description, blocking
ExecutionPlan (record) ── the chapter's sole output

ExecutionPlanService                              [orchestrator]
  ├─ generate(PlanningBlueprint): ExecutionPlan
  ├─ uses: ExecutionPlanGenerator, ExecutionHistoryService, ExecutionMetrics, ExecutionEventPublisher

ExecutionHistoryService ── record/forStudent/recent/statistics
ExecutionAuditService   ── record/forStudent/forSession/recent
ExecutionMetrics        ── live counters (LongAdder/DoubleAdder)
ExecutionMetricsService ── facade over ExecutionMetrics + ExecutionHistoryService
ExecutionMapper         ── ExecutionPlan → ExecutionDTO
```

## 10. Execution flow diagram

```
PlanningBlueprint.teachingFlow (List<PlanningStep>)
        │
        ▼
ExecutionStepGenerator.generate
  ├─ map each PlanningStep → ExecutionAction (actionFor)
  ├─ append CONFIDENCE_CHECK after MINI_ASSESSMENT, if absent
  ├─ append trailing SESSION_COMPLETION
        │  (provisionally numbered, linear dependency chain)
        ▼
ExecutionSequenceBuilder.order
  ├─ stable-sort by ExecutionStage declaration order
  ├─ renumber 1..n
  ├─ rewire dependencies to the new numbering
        │
        ├──▶ ExecutionSequenceBuilder.checkpoints
        │      └─ extract evaluative steps (KNOWLEDGE_CHECK, MINI_ASSESSMENT, ...) in order
        ▼
ExecutionValidation.validate
  ├─ non-empty step list
  ├─ contiguous 1..n numbering, no duplicates
  ├─ every dependency references a strictly earlier step
  ├─ trailing SESSION_COMPLETION step present
        ▼
ExecutionFactory.build
  ├─ assign executionPlanId ("exec-" prefix)
  ├─ compute ExecutionConfidence (stage coverage × validation outcome)
  ├─ compute ExecutionSummary highlights (step/checkpoint/duration/coverage)
  ├─ compute ExecutionExplanation findings (created / validation-failed / low-coverage)
  ├─ sum estimatedSessionDurationMinutes from step durations
        ▼
ExecutionPlan  ◀── STOP (this chapter's output)
```

## 11. How Chapter 10A (Adaptive Tutor Core) will consume `ExecutionPlan`

Chapter 10A's Adaptive Tutor Core is the first chapter that actually runs a tutoring session. It
will take an `ExecutionPlan` — most likely fetched via `executionPlanId` after an
`ExecutionPlanGeneratedEvent`/`ExecutionPlanStoredEvent`, or passed directly in-process
immediately after `ExecutionPlanService#generate` returns one — and walk its `steps()` in order,
using each `ExecutionStep`'s `action`, `objective`, `expectedOutcome`, and `dependencies` to
drive actual tutoring content and conversation, while consulting `checkpoints()` to know where to
pause for evaluation before continuing.

The boundary is the same shape as this chapter's own input boundary: 10A should read an
`ExecutionPlan`'s public accessors exactly once at its own extraction point (mirroring
`ExecutionContext.from`), and never reach back through it into `ExecutionContext`,
`PlanningBlueprint`, or anything further upstream. `ExecutionPlan.steps()`,
`.checkpoints()`, `.estimatedSessionDurationMinutes()`, and `.confidence()` are the fields 10A is
expected to build from; `.summary()` and `.explanation()` exist for human/audit consumption and
aren't inputs to session execution.

This chapter does not implement any part of 10A — no student interaction, no conversational AI
responses, no real-time adaptation, no lesson execution. Implementation stops at `ExecutionPlan`,
pending approval to begin Chapter 10A.
