# Chapter 9B: Cognitive Decision Engine (Decision Intelligence Engine)

## What this is, and why it's Chapter 9B specifically

`com.smart.tutor.decisioncontext` (Chapter 9A) assembles a `DecisionContext` and evaluates which
`DecisionRule`s are satisfied -- but its own class-level javadoc is explicit that it stops there:
*"Do NOT choose tutoring actions... Chapter 9B's Cognitive Decision Engine will need this."*
Chapter 9B was never built. `com.smart.tutor.decisionintelligence` is that missing layer -- it
turns a `DecisionContext` + `RuleEvaluationReport` into an actual chosen `TutoringAction`, with
confidence, alternatives, explainability, simulation, and an audit trail. It does not re-implement
context assembly or rule evaluation; it calls `DecisionRuleEngine.evaluate()` directly.

Controller: `DecisionIntelligenceController` at `/api/v1/decision/intelligence`, matching the
existing `/api/v1/decision/context` versioning rather than the unversioned `/api/...` style used
elsewhere -- this chapter is a direct continuation of that one.

## The seven candidate actions

`TutoringAction` maps 1:1 to the five existing `DecisionRule` implementations, plus two actions
with no single corresponding rule:

| Action | Primarily driven by |
|---|---|
| `ADVANCE_NEXT_CONCEPT` | High mastery, high prediction confidence, positive trend (`HighMasteryRule` satisfied) |
| `REINFORCE_CURRENT_CONCEPT` | Mid-range mastery -- the default when nothing else stands out |
| `REDUCE_DIFFICULTY` | Low mastery, low prediction confidence |
| `INCREASE_CHALLENGE` | High mastery *and* high consistency (`HighMasteryRule` satisfied) |
| `PROVIDE_HINT_SUPPORT` | High hint dependency (`HintDependencyRule` failed) |
| `TRIGGER_REVISION` | Weak retention (`RevisionRule` / `WeakRetentionRule` failed) |
| `ESCALATE_TO_HUMAN` | Many rules failing at once, low prediction confidence (`LowConfidenceRule` failed) |

## Request flow

```
DecisionContextService.latestContextForStudent(studentId)   [Chapter 9A - reused, not rebuilt]
        |
        v
   DecisionContext
        |
        v
  DecisionRuleEngine.evaluate()                              [Chapter 9A - reused, not rebuilt]
        |
        v
  RuleEvaluationReport
        |
        v
  DecisionFactorAnalyzer  -->  List<DecisionFactor>           (multi-factor decision analysis)
        |
        v
  ActionScorer  -->  List<CandidateActionScore>, ranked       (scores all 7 candidates + rule bonuses)
        |
        +--> DecisionConfidenceScorer  -->  DecisionConfidence  (reuses ContextHealthService for completeness)
        +--> DecisionExplainer         -->  DecisionExplanation
        |
        v
  Decision { chosenAction = top-ranked, alternatives = the rest }
```

`DecisionIntelligenceService.decide(studentId)` runs this read-only and is `@Cacheable` (cache
`decisionIntelligenceDecisions`, the same app-wide `CacheManager` the other two platforms use).
`commit(studentId)` evicts the cache, re-runs it, and persists a `DecisionHistory` row (chosen
action, confidence, summary) and a `DecisionAudit` row (rule counts, alternatives considered,
context completeness, whether the AI narrative was used) -- migration `V8`.

## Multi-factor analysis and confidence scoring

`DecisionFactorAnalyzer` extracts 7 weighted factors from the context and rule report: mastery
level, prediction confidence, hint dependency, retention, mastery trend, consistency, and rule
satisfaction ratio. `ActionScorer` combines these (plus a bonus when a specific named rule
satisfied/failed reinforces that action) into a 0-1 score per candidate action.

`DecisionConfidenceScorer` blends four things into an overall confidence: the top action's score
(40%), context completeness from the existing `ContextHealthService` (30%), raw prediction
confidence (20%), and the score margin between the top action and its runner-up (10%) -- a
narrow margin lowers confidence even if the top score itself is high, since it means two actions
were nearly tied.

## Decision Simulation and Scenario Comparison

`DecisionSimulator` does **not** attempt to reconstruct a modified `DecisionContext` (its
constructor is intentionally not public outside `decisioncontext`). Instead it re-runs the same
rule evaluation against the real context, then overrides specific *factor* values (e.g.
`masteryLevel: 0.99`) before re-scoring -- a "what if this signal read differently" simulation
that never touches persistence. `ScenarioComparisonService` runs a baseline decision plus any
number of named scenarios and reports whether any of them would have changed the recommended
action.

## AI-assisted Decision Support

`DecisionNarrativeAgent` follows the same pattern as the Learning Insights Engine's
`ActionableInsightAgent`: `AiAgent`/`LlmGateway`/`PromptTemplateService`/`PromptLibrary`, a new
prompt (`decision_narrative_system.md`), and a rule-based fallback (the deterministic
`DecisionExplanation.summary()`) so a `Decision` is always fully formed even if the LLM call
fails. `DecisionNarrativeGenerator.withNarrative()` wraps an existing `Decision` with the richer,
teacher-facing text -- it's an explicit opt-in step (`GET .../decide/{id}/narrated`), not part of
the base `decide()` call, so the default path never depends on an LLM being reachable.

## Dashboard Support

`DecisionIntelligenceDashboardService` aggregates the last 200 persisted `DecisionHistory` rows
into an action-distribution map, a confidence-band distribution, and an average confidence score.

## REST API

All endpoints are under `/api/v1/decision/intelligence`.

| Method | Path | Returns |
|---|---|---|
| GET | `/decide/{studentId}` | `Decision` (cached, not persisted) |
| GET | `/decide/{studentId}/narrated` | Same, with the AI narrative filled in |
| POST | `/decide/{studentId}/commit` | `Decision`, persisted to `decision_history`/`decision_audit` |
| POST | `/simulate/{studentId}` | `Decision` under a `Map<String,Double>` of factor overrides |
| POST | `/compare/{studentId}` | `ScenarioComparison` given a list of named scenarios |
| GET | `/history/{studentId}` | Past `DecisionHistory` rows |
| GET | `/audit?studentId=` | Past `DecisionAudit` rows |
| GET | `/dashboard` | `DecisionIntelligenceDashboard` |
| DELETE | `/cache/{studentId}` | Evicts the cached decision |

Every endpoint requires a `DecisionContext` to already exist for the student (built via the
existing `POST /api/v1/decision/context/build`); if none exists, these return an
`IllegalStateException` naming that endpoint rather than silently fabricating one.

## Tests

`DecisionIntelligenceTestFixtures` builds a **real** `DecisionContext` via the existing public
`DecisionContextFactory` (not a mock) so tests exercise the actual Chapter 9A assembly path.
Unit tests cover `DecisionFactorAnalyzer`, `ActionScorer` (high-mastery vs. low-mastery/low-
confidence scenarios), `DecisionExplainer`, and a component test (`DecisionIntelligenceEngineTest`)
that wires every real collaborator together, including the simulator. `DecisionIntelligenceServiceTest`
mocks only `DecisionContextService` to verify `decide()` doesn't persist while `commit()` does.
`DecisionIntelligenceControllerIT` boots the real Spring context against H2, mocking only
`DecisionContextService`.
