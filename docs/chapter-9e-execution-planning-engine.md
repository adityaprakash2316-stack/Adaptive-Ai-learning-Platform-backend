# Chapter 9E — Execution Planning Engine

## 1. Why planning is separated from strategy selection

Chapter 9D's Strategy Selection Engine answers a single question: *which teaching strategy
fits this student right now?* That's a ranking problem over candidate strategies, informed by
diagnosis, reasoning, and decision context. Turning a chosen strategy into an actual lesson
flow — what order to introduce, demonstrate, practice, and assess — is a different kind of
problem: a sequencing and structuring problem, with its own vocabulary (`PlanningStep.StageType`,
`PlanningProfile.TeachingStyle`, difficulty progression) that has nothing to do with *why* a
strategy was chosen.

Collapsing the two into one engine would mean every change to lesson-flow logic risks touching
strategy-ranking logic, and vice versa — exactly the kind of coupling Clean Architecture's
separation of concerns exists to prevent. Splitting them means:

- Strategy Selection can be re-tuned (new ranking signals, new diagnosis inputs) without
  touching a single planning class.
- Planning can grow new teaching styles, stage types, or blueprint shapes without touching
  strategy ranking.
- Each engine has one reason to change (Single Responsibility Principle), and each is
  independently testable against a plain input record (`StrategyResult` in, `PlanningBlueprint`
  out) with no shared mutable state.

## 2. Why the planner consumes only `StrategyResult`

The brief's INPUT section is explicit: this engine receives *only* `StrategyResult` and must
never call Prediction, Reasoning, Learning Diagnosis, `DecisionContext`, Memory, or the
Knowledge Graph directly. That boundary is enforced mechanically, not just by convention:

- `PlanningContext.from(StrategyResult)` is the *only* place in the `planning` package that
  touches a `StrategyResult`. Every field the engine needs is copied out once, into an
  immutable snapshot with no live reference back upstream.
- Every other class in the package — `PlanningAnalyzer`, `ExecutionPlanner`, `PlanningFactory`,
  `ExecutionPlanningEngine` — takes a `PlanningContext`, never a `StrategyResult`. There is no
  code path by which one of these classes could reach further upstream even by accident,
  because they never hold a reference to anything upstream in the first place.

This keeps the chapter's input contract a compile-time property of the code, not just a rule
written in a comment: adding a call to, say, the Knowledge Graph inside `PlanningAnalyzer` would
require first threading a new dependency through `PlanningAnalyzer`'s constructor and importing
a type from a package this chapter has no business depending on — a change that stands out in
review rather than hiding inside existing logic.

## 3. Why execution is NOT performed here

A `PlanningBlueprint` describes a lesson's *shape* — its stages, their order, and where
practice/assessment/revision sit within that order. It does not:

- Execute the lesson or talk to the student (no session, no chat turn, no UI).
- Generate quizzes, hints, or any actual content for a stage.
- Adapt in real time to how the student is doing mid-lesson.

Those are all fundamentally different concerns with different inputs (live student responses,
content generation, real-time adaptation) and different failure modes (a bad blueprint is a
planning bug; a bad hint is a content-generation bug). Keeping them separate means the blueprint
this chapter produces is a stable, inspectable artifact — you can look at a `PlanningBlueprint`
and know exactly what lesson shape a student will see without needing to run the lesson itself.

## 4. Why the blueprint is reusable

`PlanningBlueprint` carries no live references to a student's session, no timestamps that only
make sense "now," and no mutable state. It's a plain, self-contained description: given the same
`StrategyResult`, `ExecutionPlanningEngine.plan(...)` is deterministic (bar the newly generated
`blueprintId`/`createdAt`). That means:

- The same blueprint shape can be replayed for a different student who was matched to the same
  strategy, without re-running planning.
- Chapter 9F (or any other downstream consumer) can persist, cache, or diff blueprints, because
  they're just data — a `record`, not an object with behavior tied to a specific execution.
- Testing is straightforward: build a `PlanningContext`, call `analyze`/`plan`/`build`, assert on
  the resulting record. No mocks of live session state required.

## 5. Architecture diagram

```
                     ┌───────────────────────┐
                     │   StrategyResult       │   (Chapter 9D output — not modified)
                     └───────────┬────────────┘
                                 │
                                 ▼
                     ┌───────────────────────┐
                     │  PlanningContext.from  │   (the ONE extraction boundary)
                     └───────────┬────────────┘
                                 │
                                 ▼
                  ┌──────────────────────────────┐
                  │   ExecutionPlanningEngine     │   (coordinator, stateless)
                  └───────┬──────────┬────────────┘
                          │          │
             ┌────────────┘          └────────────┐
             ▼                                     ▼
   ┌───────────────────┐                 ┌───────────────────┐
   │  PlanningAnalyzer   │──PlanningProfile─▶│  ExecutionPlanner   │
   └───────────────────┘                 └─────────┬─────────┘
                                                     │ PlanningSequence
                                                     ▼
                                          ┌───────────────────┐
                                          │  PlanningFactory     │
                                          └─────────┬─────────┘
                                                     │
                                                     ▼
                                          ┌───────────────────┐
                                          │  PlanningBlueprint  │  ◀── STOP (chapter output)
                                          └─────────┬─────────┘
                                                     │
                          ┌──────────────────────────┼──────────────────────────┐
                          ▼                          ▼                          ▼
              ┌──────────────────┐      ┌──────────────────┐      ┌──────────────────┐
              │ PlanningHistory-   │      │ PlanningAudit-     │      │ PlanningMetrics /  │
              │ Service (persist)  │      │ Service (audit)    │      │ MetricsService      │
              └──────────────────┘      └──────────────────┘      └──────────────────┘
```

`ExecutionPlanningService` wraps `ExecutionPlanningEngine` with the persistence/audit/metrics/
event orchestration shown above; the engine itself stays pure.

## 6. Sequence diagram

```
Caller              PlanningController      ExecutionPlanningService   ExecutionPlanningEngine   PlanningAnalyzer   ExecutionPlanner   PlanningFactory   HistoryService   AuditService   PlanningMetrics   EventPublisher
  │  POST /create           │                        │                          │                     │                  │                 │                 │               │               │                 │
  │─────────────────────────▶                        │                          │                     │                  │                 │                 │               │               │                 │
  │                         │──toStrategyResult()────▶│                          │                     │                  │                 │                 │               │               │                 │
  │                         │                        │──publishStarted─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────▶│
  │                         │                        │──plan(strategyResult)───▶│                     │                  │                 │                 │               │               │                 │
  │                         │                        │                          │──from(result)───────▶ PlanningContext   │                 │                 │               │               │                 │
  │                         │                        │                          │──analyze(context)──▶│                  │                 │                 │               │               │                 │
  │                         │                        │                          │◀────PlanningProfile─│                  │                 │                 │               │               │                 │
  │                         │                        │                          │──plan(profile)──────────────────────────▶│                 │                 │               │               │                 │
  │                         │                        │                          │◀────PlanningSequence───────────────────│                 │                 │               │               │                 │
  │                         │                        │                          │──build(ctx,profile,seq)─────────────────────────────────────▶│                 │               │               │                 │
  │                         │                        │                          │◀───────────────PlanningBlueprint──────────────────────────│                 │               │               │                 │
  │                         │                        │◀───PlanningBlueprint─────│                     │                  │                 │                 │               │               │                 │
  │                         │                        │──record(blueprint)───────────────────────────────────────────────────────────────────────────────────▶│               │               │                 │
  │                         │                        │──publishStored───────────────────────────────────────────────────────────────────────────────────────────────────────────────────────▶│
  │                         │                        │──record(blueprint)─────────────────────────────────────────────────────────────────────────────────────────────────▶│               │                 │
  │                         │                        │──publishAudited──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────▶│
  │                         │                        │──recordPlanCreated()────────────────────────────────────────────────────────────────────────────────────────────────────────────────▶│               │
  │                         │                        │──publishCompleted─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────▶│
  │                         │◀──PlanningBlueprint─────│                          │                     │                  │                 │                 │               │               │                 │
  │                         │──toDto(blueprint)──────▶│ (PlanningMapper)         │                     │                  │                 │                 │               │               │                 │
  │◀──201 PlanningDTO───────│                        │                          │                     │                  │                 │                 │               │               │                 │
```

On any `RuntimeException` from planning, history, or audit, `ExecutionPlanningService` records a
planning failure metric, publishes `PlanningFailedEvent`, and rethrows — no partial blueprint is
ever returned to the caller.

## 7. Package diagram

```
com.smart.tutor.planning              — pure domain + orchestration (this chapter's core)
com.smart.tutor.planning.dto          — wire-level request/response shapes
com.smart.tutor.model                 — PlanningHistory, PlanningAudit (JPA entities)
com.smart.tutor.repository            — PlanningHistoryRepository, PlanningAuditRepository
com.smart.tutor.event                 — the 5 lifecycle events + PlanningEventPublisher
com.smart.tutor.controller            — PlanningController (HTTP boundary)

Dependency direction (allowed):
  controller → planning, planning.dto
  planning   → planning.dto, model, repository, event, (strategy, decisioncontext — read-only, upstream)
  planning.dto, model, repository, event → (no dependency back into planning's engine classes)
```

## 8. Class diagram (core planning package)

```
PlanningContext (record)
  ├─ from(StrategyResult): PlanningContext        [the one extraction boundary]

ExecutionPlanningEngine
  ├─ plan(StrategyResult): PlanningBlueprint
  ├─ uses: PlanningAnalyzer, ExecutionPlanner, PlanningFactory

PlanningAnalyzer
  ├─ analyze(PlanningContext): PlanningProfile

ExecutionPlanner
  ├─ plan(PlanningProfile): PlanningSequence

PlanningFactory
  ├─ build(PlanningContext, PlanningProfile, PlanningSequence): PlanningBlueprint
  ├─ produces: PlanningConfidence, PlanningExplanation, PlanningSummary

PlanningProfile (record) ── stageOrder: List<PlanningStep.StageType>
PlanningSequence (record) ── steps: List<PlanningStep>; positionOf(StageType): Optional<Integer>
PlanningStep (record) ── order, stage, label, description
PlanningBlueprint (record) ── the chapter's sole output

ExecutionPlanningService                        [orchestrator]
  ├─ plan(StrategyResult): PlanningBlueprint
  ├─ uses: ExecutionPlanningEngine, PlanningHistoryService, PlanningAuditService,
  │        PlanningMetrics, PlanningEventPublisher

PlanningHistoryService ── record/forStudent/recent/statistics
PlanningAuditService   ── record/forStudent/forSession/recent
PlanningMetrics        ── live counters (LongAdder/DoubleAdder)
PlanningMetricsService ── facade over PlanningMetrics + PlanningHistoryService
PlanningMapper         ── PlanningBlueprint → PlanningDTO
```

## 9. How Chapter 9F will consume `PlanningBlueprint`

Chapter 9F's Execution Plan Generator is the next and final step before an actual lesson can
run. It will take a `PlanningBlueprint` — most likely fetched via `blueprintId` after a
`PlanningCompletedEvent`, or passed directly in-process by whatever orchestrates the chapters —
and turn its `teachingFlow` (an ordered `PlanningSequence` of `PlanningStep`s) into concrete,
executable steps: actual content for each stage, actual timing, actual delivery mechanics.

The boundary is the same shape as this chapter's own input boundary: 9F should read a
`PlanningBlueprint`'s public accessors exactly once at its own extraction point (mirroring
`PlanningContext.from`), and never reach back through it into `PlanningContext`, `StrategyResult`,
or anything further upstream. `PlanningBlueprint.teachingFlow()`, `.difficultyProgression()`,
`.practicePosition()` / `.assessmentPosition()` / `.revisionPosition()`, and `.confidence()` are
the fields 9F is expected to build from; `.teacherSummary()` and `.explanation()` exist for
human/audit consumption and aren't inputs to lesson execution.

This chapter does not implement any part of 9F — no execution steps, no content generation, no
adaptive tutor logic, no reinforcement learning, no quizzes, no hints. Implementation stops at
`PlanningBlueprint`, pending approval to begin Chapter 9F.
