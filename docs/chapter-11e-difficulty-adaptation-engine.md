# Chapter 11E -- Difficulty Adaptation Engine

## Why Difficulty Adaptation is separated from Knowledge Gap Detection

Knowledge Gap Detection (Chapter 11D) answers "why is this concept hard for
this student" -- it produces a `KnowledgeGapReport` full of missing concepts,
weak concepts, prerequisite gaps, and revision needs, each with its own
severity and reason. The Difficulty Adaptation Engine asks a narrower, later
question: "given everything we already know -- analytics, personalization,
recommendations, and gaps -- what level of challenge should the next tutoring
activity be pitched at." It never re-derives which concepts are weak or why;
it treats `KnowledgeGapReport#severity()` and the four gap counts as a single
read-only signal alongside mastery, pace, and engagement.

Keeping the two engines separate means Knowledge Gap Detection never has to
reason about challenge bands or step-up/step-down policy, and Difficulty
Adaptation never has to recompute prerequisite graphs or concept dependency
analysis -- it just asks Chapter 11D for its read-only preview and reads flat
fields off the result.

## Why difficulty selection does not change the learning profile

`DifficultyAdaptationService#evaluate` reads from `LearningAnalyticsReport`,
`PersonalizationProfile`, `RecommendationResult`, `KnowledgeGapReport`,
`StudentLearningProfile`, and the four raw history repositories
(`TutorHistory`, `InteractionHistory`, `FeedbackHistory`,
`AdaptationHistory`). It writes only to `difficulty_history`,
`difficulty_audit`, and the in-memory `DifficultyMetrics` counters. It never
updates `StudentLearningProfile`, Memory, or the Knowledge Graph, never
recommends topics, never detects knowledge gaps, never creates learning
paths, and never performs tutoring. `DifficultyProfile` is a pure read-model:
`DifficultyAdaptationService#preview` produces the same profile with zero
persistence, and a new history/audit row is written only when `evaluate` is
called explicitly.

## How multiple signals are combined to determine an appropriate challenge level

Three evaluators each look at a different slice of `DifficultyContext` and
return an independent 0..1 score plus a directional reading:

- `LearningPaceEvaluator` blends learning velocity and accuracy (penalized for
  high average attempt counts) into a pace score and classifies the student as
  `TOO_SLOW`, `ON_PACE`, or `TOO_FAST`.
- `ChallengeLevelEvaluator` blends average interaction confidence, engagement,
  and the inverse of knowledge-gap severity into a challenge-balance score and
  classifies the student as `SHOULD_DECREASE`, `BALANCED`, or `CAN_INCREASE`.
- `MasteryThresholdEvaluator` blends analytics mastery against the count of
  outstanding mastery/forgotten/prerequisite gaps into a readiness score and
  decides whether the student is ready for advancement.

`DifficultyAdaptationAnalyzer` combines the three scores with fixed weights
(pace 0.30, challenge balance 0.35, mastery readiness 0.35) into a single
challenge score, maps that score to a `DifficultyLevel` through
`DifficultyPolicy`, averages the three evaluator confidences, and derives one
`DifficultyAdjustment` per evaluator (`INCREASE` / `DECREASE` / `MAINTAIN`)
so the explanation stays traceable back to each signal.

## Architecture diagram

```
LearningAnalyticsReport --\
PersonalizationProfile ----\
RecommendationResult -------> DifficultyContext --> DifficultyAdaptationEngine --> DifficultyResult
KnowledgeGapReport ---------/                              |                              |
StudentLearningProfile ----/                                v                              v
TutorHistory / InteractionHistory /              DifficultyAdaptationManager        DifficultyFactory
FeedbackHistory / AdaptationHistory                          |                              |
                                                               v                              v
                                                  DifficultyAdaptationAnalyzer         DifficultyProfile
                                                   /        |         \
                                        LearningPace  ChallengeLevel  MasteryThreshold
                                        Evaluator     Evaluator       Evaluator
```

## Sequence diagram

```
Client -> DifficultyController: POST /api/v1/difficulty/evaluate
DifficultyController -> DifficultyAdaptationService: evaluate(studentId)
DifficultyAdaptationService -> DifficultyEventPublisher: publishStarted
DifficultyAdaptationService -> LearningAnalyticsService: preview(studentId)
DifficultyAdaptationService -> PersonalizationService: preview(studentId)
DifficultyAdaptationService -> RecommendationService: preview(studentId)
DifficultyAdaptationService -> KnowledgeGapService: preview(studentId)
DifficultyAdaptationService -> Repositories: load profile + history
DifficultyAdaptationService -> DifficultyContext: from(...)
DifficultyAdaptationService -> DifficultyAdaptationEngine: adapt(context)
DifficultyAdaptationEngine -> DifficultyAdaptationManager: process(context)
DifficultyAdaptationManager -> DifficultyAdaptationAnalyzer: analyze(context)
DifficultyAdaptationAnalyzer -> LearningPaceEvaluator: evaluate(context)
DifficultyAdaptationAnalyzer -> ChallengeLevelEvaluator: evaluate(context)
DifficultyAdaptationAnalyzer -> MasteryThresholdEvaluator: evaluate(context)
DifficultyAdaptationAnalyzer --> DifficultyAdaptationManager: DifficultyRecommendation
DifficultyAdaptationManager --> DifficultyAdaptationEngine: DifficultyRecommendation
DifficultyAdaptationEngine --> DifficultyAdaptationService: DifficultyResult
DifficultyAdaptationService -> DifficultyFactory: build(studentId, context, result)
DifficultyFactory --> DifficultyAdaptationService: DifficultyProfile
DifficultyAdaptationService -> DifficultyEventPublisher: publishCalculated
DifficultyAdaptationService -> DifficultyHistoryService: record(profile)
DifficultyAdaptationService -> DifficultyAuditService: record(id, context, recommendation)
DifficultyAdaptationService -> DifficultyEventPublisher: publishStored
DifficultyAdaptationService -> DifficultyMetrics: recordProfileGenerated(recommendation)
DifficultyAdaptationService -> DifficultyEventPublisher: publishCompleted
DifficultyAdaptationService --> DifficultyController: DifficultyProfile
DifficultyController -> DifficultyMapper: toDto(profile)
DifficultyController --> Client: DifficultyDTO
```

## Package diagram

```
difficulty/
  DifficultyAdaptationEngine.java        orchestrates DifficultyAdaptationManager
  DifficultyAdaptationService.java       builds context from repositories + analytics + personalization + recommendation + gaps, persists, publishes events
  DifficultyAdaptationManager.java       delegates to DifficultyAdaptationAnalyzer
  DifficultyAdaptationAnalyzer.java      coordinates the three evaluators, derives challenge score/confidence/adjustments
  DifficultyContext.java                 immutable snapshot of all allowed inputs
  DifficultyResult.java                  terminal wrapper around DifficultyRecommendation
  DifficultyProfile.java                 terminal output record
  DifficultySummary.java                 headline + highlights
  DifficultyScore.java                   0..1 value + LOW/MEDIUM/HIGH band
  DifficultyConfidence.java              0..1 value + LOW/MEDIUM/HIGH band
  DifficultyRecommendation.java          level + score + confidence + adjustments + explanation
  DifficultyAdjustment.java              source + direction + weight + reason
  DifficultyLevel.java                   VERY_EASY..ADVANCED
  DifficultyHistory.java / Repository / Service
  DifficultyAudit.java / Repository / Service
  DifficultyMetrics.java / Service
  DifficultyStatistics.java / Service
  LearningPaceEvaluator.java
  ChallengeLevelEvaluator.java
  MasteryThresholdEvaluator.java
  DifficultyPolicy.java                  score -> level mapping, step up/down
  DifficultyFactory.java                 assembles DifficultyProfile from context + result
  DifficultyMapper.java                  profile -> DifficultyDTO
  dto/DifficultyDTO.java
  dto/DifficultyEvaluateRequest.java
  event/DifficultyEvaluationStartedEvent.java
  event/DifficultyCalculatedEvent.java
  event/DifficultyStoredEvent.java
  event/DifficultyCompletedEvent.java
  event/DifficultyEventPublisher.java
```

## Difficulty adaptation pipeline

```
1. DifficultyContext.from(...)          snapshot analytics, personalization, recommendation, gaps, history
2. LearningPaceEvaluator.evaluate       pace score + TOO_SLOW/ON_PACE/TOO_FAST
3. ChallengeLevelEvaluator.evaluate     challenge balance score + SHOULD_DECREASE/BALANCED/CAN_INCREASE
4. MasteryThresholdEvaluator.evaluate   readiness score + ready-for-advancement flag
5. DifficultyAdaptationAnalyzer.analyze weighted combination -> challenge score -> DifficultyPolicy.levelFor
6. DifficultyFactory.build              DifficultyProfile with supporting factors + summary
7. DifficultyHistoryService.record      difficulty_history row
8. DifficultyAuditService.record        difficulty_audit row
9. DifficultyMetrics.recordProfileGenerated
10. DifficultyEventPublisher            started -> calculated -> stored -> completed
```

## Difficulty decision matrix

| Pace      | Challenge Balance | Mastery Readiness | Adjustment Direction |
|-----------|--------------------|--------------------|-----------------------|
| TOO_FAST  | CAN_INCREASE       | Ready              | INCREASE (all three)  |
| ON_PACE   | BALANCED           | Not ready, mid-range readiness | MAINTAIN (all three) |
| TOO_SLOW  | SHOULD_DECREASE    | Not ready, readiness <= 0.35 | DECREASE (all three) |
| Mixed     | Mixed              | Mixed              | Independent per-evaluator direction, combined score decides the final `DifficultyLevel` via `DifficultyPolicy` |

`DifficultyPolicy` then maps the combined 0..1 challenge score onto six
bands: `VERY_EASY` (< 0.15), `EASY` (< 0.35), `MODERATE` (< 0.55),
`MODERATELY_CHALLENGING` (< 0.70), `CHALLENGING` (< 0.85), and `ADVANCED`
(>= 0.85).

## How Chapter 11F (Goal & Learning Path Engine) will consume DifficultyProfile

Chapter 11F is expected to read `DifficultyProfile` as one more read-only
input alongside `RecommendationResult` and `KnowledgeGapReport` when it
sequences topics into a learning path: `recommendedDifficulty` and
`challengeScore` tell it how steeply to ramp difficulty across path steps,
while `supportingFactors` and `adaptationSummary` give it human-readable
justification text it can surface without recomputing anything. Chapter 11F
must call `DifficultyAdaptationService#preview` (or read the latest
`DifficultyHistory` row) rather than reaching into `DifficultyAdaptationEngine`
or the evaluators directly, preserving the same read-only-preview contract
that Chapter 11E itself uses against Chapters 11A-11D.
