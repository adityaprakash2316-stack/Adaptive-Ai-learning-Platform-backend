# Tutor Plan Orchestration

## What this is

`POST /api/v1/tutor-plan` runs a student through the platform's existing
decision-making pipeline in one call instead of five:

```
DecisionContext (existing)
     │
     ▼
ReasoningService.analyze()          -- Chapter 9B
     │
     ▼
LearningDiagnosisService.diagnose() -- Chapter 9C
     │
     ▼
StrategySelectionService.select()   -- Chapter 9D
     │
     ▼
ExecutionPlanningService.plan()     -- Chapter 9E
     │
     ▼
ExecutionPlanService.generate()     -- Chapter 9F
     │
     ▼
TutorPlanResponse (reasoning + diagnosis + strategy + plan + execution)
```

## Why this exists instead of a new "Reasoning/Knowledge Graph/Multi-Agent
## Platform"

A separate set of prompts proposed building Phase 9A (Knowledge Graph),
9B (Multi-Agent), and 9C (Reasoning & Planning) as new, generic
enterprise platforms. Checked against this codebase directly:
`KnowledgeGraphService`, the `reasoning`/`diagnosis`/`strategy`/`planning`/
`execution` packages, and the `workflow` package already implement
almost everything those phases described, under this project's own
chapter numbering. Building a second, parallel "Agent"/"KnowledgeNode"/
"GoalService" architecture next to all of that would not have added
capability -- it would have created two systems that both claim to
reason and plan, with no way to keep them in sync.

The one genuine gap was that nothing chained the existing five stages
together end to end for a caller that just wants "what should this
student do next" in one request. `TutorPlanController`/`TutorPlanService`
fill exactly that gap and nothing else -- every field in the response
comes from an existing engine/mapper; no new reasoning, diagnosis,
strategy, planning, or execution logic was added anywhere.

## Endpoint

| Method | Path                | Body                    | Notes |
|--------|---------------------|--------------------------|-------|
| POST   | `/api/v1/tutor-plan`| `{ "studentId": 123 }`   | 404 if no `DecisionContext` has been built for this student yet, matching every other chapter controller's own behavior |

The four individual stage endpoints (`/api/v1/reasoning/analyze`,
`/api/v1/strategy/select`, `/api/v1/planning/create`,
`/api/v1/execution/generate`) are unchanged and still work exactly as
before for callers that only want one stage.

## Still genuinely missing from the roadmap discussed

- A formal `AgentRegistry`/multi-provider agent abstraction -- not built
  here, since the existing five-stage pipeline already covers the
  "specialized components collaborating" need for a single, fixed
  pipeline. Only worth building if you actually need *dynamically
  selected* or *parallel* agents, not a fixed sequence.

## Update: Memory integration

`TutorPlanService` also records a `PLAN_GENERATED` entry via
`StudentMemoryService` (see `docs/MEMORY_PLATFORM.md`) after each
successful run, so every generated plan leaves a durable, cross-session
trace of what strategy was chosen and why.

## Update: wired into the live tutoring flow

`TutoringService` (the class actually reachable from `VoiceController` and
the chat/tutoring controllers) now calls `TutorPlanService.buildPlan()`
before invoking `HintGeneratorAgent`/`VerificationAgent`, and appends a
short structured summary (knowledge readiness, learning style, learning
foundation, recommended strategy + reason) to the prompt sent to the LLM
-- the actual "backend decides, then tells the LLM what it decided"
behavior, not just an isolated endpoint nothing else calls.

This is defensive by design: if no `DecisionContext` exists yet for the
student (the common case today, since nothing currently builds one
automatically during a live turn) or the pipeline throws for any reason,
`TutoringService` falls back to exactly its old behavior -- no extra
context, same prompt as before this change. A live tutoring turn can
never fail or degrade because of this integration.

**What would make this matter for every turn, not just some:** something
needs to actually call `DecisionContextService`'s build pipeline (which
needs a `PredictionResponse` from the ML engine) during/before a live
turn. That's ml-engine-dependent and wasn't done here -- ask if you want
it built next.

## Update: automatic DecisionContext trigger

`TutoringService.startSession` now calls a new private
`ensureDecisionContextBuilt(studentId, sessionId)` once per session
(not once per turn, to avoid an ml-engine call on every message):

1. Skip entirely if `DecisionContextService.latestContextForStudent`
   already has something for this student.
2. Otherwise, look up the student's most recent `StudentBehavior` row
   (`StudentBehaviorRepository.findFirstByStudentIdOrderByTimestampDesc`).
   If there isn't one yet, do nothing -- there's no `FeatureVector` to
   extract, so no prediction is possible.
3. If there is one, run it through the existing `FeatureExtractorService`
   -> `PredictionService.predict(...)` -> `DecisionContextService.buildAndValidate(...)`
   pipeline -- the same three calls `DecisionContextController` already
   exposes individually, just sequenced automatically here.

Wrapped in a single try/catch exactly like `buildTutorPlanContext`
below it: no behavior row yet, the ml-engine being unreachable, or any
other failure is logged and swallowed, never surfaced to the student.
Session start behaves exactly as before this existed whenever step 2 or
3 can't complete.

This closes the gap above for any student who already has at least one
recorded behavior row by the time they start a session -- it does not
generate a behavior row on the spot, so a student's very first-ever
turn on the platform still won't have one to build from yet.
