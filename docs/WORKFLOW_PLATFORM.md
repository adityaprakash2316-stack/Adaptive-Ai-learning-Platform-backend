# Workflow & Pipeline Platform

## What this is

Two existing packages already implement almost all of Doc 3's "Enterprise
AI Workflow Platform" brief: `workflow/` (definition, state machine,
scheduling, dashboards, maintenance) and `pipeline/` (versioning,
lifecycle, recovery, execution history, coordination). Before adding
anything, every item in the brief was checked against what's actually
here.

## What already existed, under different names

| Doc 3 item | Existing implementation |
|---|---|
| Definition Engine / versioning / templates | `pipeline/metadata/PipelineVersion`, `pipeline/registry/PipelineRegistryService`, `pipeline/service/PipelineCatalog` |
| Task Scheduler | `workflow/scheduler/CronScheduler`, `FixedDelayScheduler`, `FixedRateScheduler`, `DynamicScheduler`, `SchedulerManager` |
| State Machine | `workflow/WorkflowState`, `pipeline/lifecycle/PipelineLifecycleState`, `workflow/lifecycle/LifecycleTracker` |
| Recovery Engine | `pipeline/lifecycle/PipelineRecoveryService`, `workflow/exception/WorkflowExceptionHandler` |
| Monitoring | `workflow/dashboard/WorkflowDashboardService`, `pipeline/service/PipelineDashboardService` |
| Analytics | `pipeline/execution/PipelineExecutionHistory/Summary`, `pipeline/dto/PipelineStatisticsDTO` |
| Event Integration | every module already publishes its own events (`workflow/events/*`, `pipeline/events/*`) |

Building parallel versions of any of the above would only have produced
two systems claiming to do the same job with no way to keep them in
sync -- the same problem `docs/TUTOR_PLAN_ORCHESTRATION.md` already
flagged once for a different set of chapters.

## What was a genuine gap, and what was added for it

**Dynamic Workflow Routing** -- `WorkflowDispatcher` only ever ran the
exact `Workflow` instance the caller passed in; nothing picked a route
based on runtime context. Added `workflow/routing/`: `WorkflowRoute`
(a predicate plus a route key and priority), `WorkflowRouteRegistry`
(holds registered routes), and `WorkflowRouter` (returns the
highest-priority matching route key for a given `WorkflowContext`, or
empty if nothing matches). `WorkflowDispatcher.resolveRoute(context)`
exposes this. Deliberately returns a route *key*, not a `Workflow`
instance -- `Workflow<INPUT, OUTPUT>` is generically typed per workflow,
so a name-keyed instance registry can't be soundly generic; the caller,
which already knows the concrete workflow types, decides what to do with
the resolved key.

**Parallel Execution barriers** -- `AsyncExecutorService` could fire
independent async operations and track each one, but there was no way to
fan out N operations and wait for all of them together. Added
`workflow/executor/AsyncBarrier` (`runAllAndAwait` / `await`) and
`ParallelExecutionResult` (per-operation results plus succeeded/failed
counts and a `timedOut` flag). Implemented as polling against the
existing `AsyncRegistry`, matching the polling model `AsyncExecutorService`
already uses (Spring's `@Async void` return type here means there's no
`Future` to actually block on) rather than introducing an inconsistent
`CompletableFuture.allOf`-based path alongside it.

**Human-in-the-Loop Workflows** -- `data/approval/` already had a
PENDING/APPROVED/REJECTED transition (`ApprovalStatus`, `ApprovalWorkflow`,
`ApprovalRequest`), but `ApprovalRequest` is dataset-shaped
(`datasetId`, dataset-specific history) and not something a general
workflow pause/approve/reject should be forced through. Reused
`ApprovalStatus` directly (generic enough as-is) and added a
workflow-shaped counterpart next to it: `workflow/approval/`
(`WorkflowApprovalRequest`, `WorkflowApprovalRegistry`,
`WorkflowApprovalGate`), plus a new `WorkflowState.WAITING_APPROVAL`
value and `WorkflowResult.awaitingApproval(...)`. Exposed via
`POST /api/workflow/approvals` and `POST /api/workflow/approvals/{requestId}/decide`
on the existing `WorkflowController`.

## What was checked and found to need no change

**Workflow Builder (generic, no-code composition)** -- pipelines here
are fixed Java sequences (e.g. `TutorPlanService`'s
Reasoning→Diagnosis→Strategy→Planning→Execution chain), not built from a
generic no-code composer. A real generic builder is a much larger,
separately-reviewable feature (UI, a DSL or config schema, validation of
arbitrary step graphs) -- not something to bolt on as part of this pass.

**Workflow Templates (per use-case)** -- each use case in the brief
(tutoring, lesson planning, assessment generation, ...) is already its
own first-class service (`TutorPlanService`, `KnowledgeGapService`,
`RecommendationService`, ...), not a "template" wrapping a generic
engine. Wrapping them in a template abstraction now would be a rename,
not new capability.

**Workflow Security / RBAC** -- generic audit infrastructure already
exists (`operations/audit/AuditService`, `AuditEvent`), and workflow
actions taken through authenticated endpoints already flow through the
identity module's existing JWT/role infrastructure. A workflow-specific
permission model (e.g. "who may approve step X of workflow Y") is a real
gap, but is an authorization-policy design decision for whoever owns
that module, not something to add speculatively here.
