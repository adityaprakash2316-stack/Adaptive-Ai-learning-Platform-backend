# Chapter 11G -- Self Reflection Engine

## Why Self Reflection is separated from Learning Path

The Goal & Learning Path Engine (Chapter 11F) is forward-looking: it decides
what a student should work on next and produces `LearningPathResult` --
goals, a roadmap, milestones, and progress targets. The Self Reflection
Engine is backward-looking: it takes everything the AI stack has already
decided -- analytics, personalization, recommendations, gaps, difficulty,
and the learning path itself -- and asks whether those decisions actually
worked. It never edits a goal, never re-sequences a roadmap, and never
regenerates a path. Keeping the two apart means Learning Path never has to
reason about its own historical accuracy, and Self Reflection never has to
reason about what to do next -- it only reasons about what already happened.

## Why reflection evaluates decisions without modifying them

Every upstream engine in this backend is called through its `preview`
method (`LearningAnalyticsService#preview`, `PersonalizationService#preview`,
`RecommendationService#preview`, `KnowledgeGapService#preview`,
`DifficultyAdaptationService#preview`, `GoalLearningPathService#preview`).
`preview` is the read-only path each of those services already exposes for
downstream consumers -- it computes a fresh result without writing to that
engine's own history or audit tables. `SelfReflectionService` only ever
calls these `preview` methods, plus read-only repository queries for
`StudentLearningProfile` and the four raw history tables
(`TutorHistory`, `InteractionHistory`, `FeedbackHistory`,
`AdaptationHistory`). It writes only to its own `reflection_history`,
`reflection_audit`, and the in-memory `ReflectionMetrics` counters, and it
never touches `StudentLearningProfile`, Memory, the Knowledge Graph, or any
other engine's tables. This is why the engine is safe to call as often as
needed -- it can never put the system in a different state than it found it.

## How reflection measures educational effectiveness

`ReflectionContext` snapshots the six upstream reports plus lightweight,
immutable views of the four history tables and the student's profile. Six
single-purpose evaluators each read a different slice of that context and
return an independent `ReflectionScore` in the 0..1 range:

- `RecommendationEvaluator` compares the average `currentSessionPerformance`
  from the first half of the student's feedback history against the second
  half, and blends that trend with the recommendation's own score and
  confidence to decide whether the recommendations likely helped.
- `DifficultyEvaluator` compares the difficulty engine's `challengeScore`
  band against the student's average interaction accuracy to flag
  difficulty that was too hard, too easy, or well matched.
- `LearningPathEvaluator` averages `currentPercentComplete /
  targetPercentComplete` across every `LearningGoalProgress` entry, with a
  small bonus for milestones reached, to score how effectively the path
  moved the student forward.
- `GoalAchievementEvaluator` counts completed, on-track, and at-risk goals
  from `LearningPathResult#learningGoals()` into a single achievement ratio.
- `StudentProgressEvaluator` compares early-window versus late-window
  interaction engagement, session completion-percentage consistency, and the
  student's mastery trend to gauge whether momentum is improving.
- `LearningEffectivenessEvaluator` reads `StudentLearningProfile`'s
  retention, mastery trend, and confidence trend fields directly to score
  overall learning improvement, knowledge growth, and confidence growth.

`DecisionEvaluator` runs all six, averages their scores into one
`decisionQuality` score, and turns each evaluator's notes into a
`ReflectionInsight`. `ReflectionFactory` then buckets every dimension's band
(`LOW` / `MEDIUM` / `HIGH`) into a `ReflectionObservation` -- a strength, a
weakness, or an improvement opportunity -- and writes a plain-language
`ReflectionSummary` headline plus per-dimension highlights.

## Architecture diagram

```
LearningAnalyticsReport ------\
PersonalizationProfile --------\
RecommendationResult -----------\
KnowledgeGapReport ---------------> ReflectionContext --> SelfReflectionEngine --> ReflectionResult
DifficultyProfile ---------------/            |                    |                     |
LearningPathResult -------------/             v                    v                     v
StudentLearningProfile --------/    SelfReflectionManager   SelfReflectionAnalyzer   ReflectionFactory
TutorHistory / InteractionHistory /                                |                     |
FeedbackHistory / AdaptationHistory                                v                     v
                                                            DecisionEvaluator       ReflectionReport
                                                       /    |    |    |    |    \
                                        Recommendation Difficulty LearningPath GoalAchievement
                                        Evaluator       Evaluator  Evaluator    Evaluator
                                                    StudentProgress   LearningEffectiveness
                                                    Evaluator          Evaluator
```

## Sequence diagram

```
Client -> ReflectionController: POST /api/v1/reflection/evaluate
ReflectionController -> SelfReflectionService: evaluate(studentId)
SelfReflectionService -> ReflectionEventPublisher: publishStarted
SelfReflectionService -> LearningAnalyticsService: preview(studentId)
SelfReflectionService -> PersonalizationService: preview(studentId)
SelfReflectionService -> RecommendationService: preview(studentId)
SelfReflectionService -> KnowledgeGapService: preview(studentId)
SelfReflectionService -> DifficultyAdaptationService: preview(studentId)
SelfReflectionService -> GoalLearningPathService: preview(studentId)
SelfReflectionService -> StudentLearningProfileRepository / History Repositories: read
SelfReflectionService -> ReflectionContext: from(...)
SelfReflectionService -> SelfReflectionEngine: generate(context)
SelfReflectionEngine -> SelfReflectionManager: process(context)
SelfReflectionManager -> SelfReflectionAnalyzer: analyze(context)
SelfReflectionAnalyzer -> DecisionEvaluator: evaluate(context)
DecisionEvaluator -> RecommendationEvaluator / DifficultyEvaluator / LearningPathEvaluator /
                      GoalAchievementEvaluator / StudentProgressEvaluator /
                      LearningEffectivenessEvaluator: evaluate(context)
DecisionEvaluator --> SelfReflectionAnalyzer: ReflectionResult
SelfReflectionService -> ReflectionFactory: build(studentId, context, outcome)
ReflectionFactory --> SelfReflectionService: ReflectionReport
SelfReflectionService -> ReflectionEventPublisher: publishGenerated
SelfReflectionService -> ReflectionHistoryService: record(report)
SelfReflectionService -> ReflectionAuditService: record(reflectionId, context, result)
SelfReflectionService -> ReflectionEventPublisher: publishStored
SelfReflectionService -> ReflectionMetrics: recordReflectionGenerated(report)
SelfReflectionService -> ReflectionEventPublisher: publishCompleted
SelfReflectionService --> ReflectionController: ReflectionReport
ReflectionController -> ReflectionMapper: toDto(report)
ReflectionController --> Client: ReflectionDTO
```

## Package diagram

```
com.smart.tutor.reflection
+-- SelfReflectionEngine / SelfReflectionManager / SelfReflectionAnalyzer
+-- SelfReflectionService
+-- DecisionEvaluator
+-- RecommendationEvaluator / DifficultyEvaluator / LearningPathEvaluator
+-- GoalAchievementEvaluator / StudentProgressEvaluator / LearningEffectivenessEvaluator
+-- ReflectionContext / ReflectionResult / ReflectionReport
+-- ReflectionScore / ReflectionConfidence / ReflectionSummary
+-- ReflectionInsight / ReflectionObservation
+-- ReflectionFactory / ReflectionMapper
+-- ReflectionHistoryService / ReflectionAuditService
+-- ReflectionMetrics / ReflectionMetricsService
+-- ReflectionStatistics / ReflectionStatisticsService
+-- dto/ (ReflectionDTO, ReflectionRequest)
+-- event/ (ReflectionStartedEvent, ReflectionGeneratedEvent,
            ReflectionStoredEvent, ReflectionCompletedEvent,
            ReflectionEventPublisher)

com.smart.tutor.model
+-- ReflectionHistory (entity)
+-- ReflectionAudit (entity)

com.smart.tutor.repository
+-- ReflectionHistoryRepository
+-- ReflectionAuditRepository

com.smart.tutor.controller
+-- ReflectionController
```

## Reflection pipeline diagram

```
[preview() calls into six upstream engines]
                |
                v
       ReflectionContext (immutable snapshot)
                |
                v
       SelfReflectionEngine.generate(context)
                |
                v
       ReflectionResult (six evaluator results + decisionQuality + insights)
                |
                v
       ReflectionFactory.build(studentId, context, outcome)
                |
                v
       ReflectionReport (score, bands, strengths, weaknesses,
                          improvement opportunities, summary)
                |
        +-------+-------+
        v               v
ReflectionHistoryService  ReflectionAuditService
        |                       |
        v                       v
 reflection_history table  reflection_audit table
                |
                v
       ReflectionMetrics (in-memory counters)
                |
                v
              STOP
```

## Decision evaluation diagram

```
ReflectionContext
   |
   +--> RecommendationEvaluator --> effectiveness, recommendationsHelped
   +--> DifficultyEvaluator ------> matchScore, difficultyAppropriate
   +--> LearningPathEvaluator ----> pathEffectiveness, averageProgressRatio
   +--> GoalAchievementEvaluator -> achievementScore, completedGoals/totalGoals
   +--> StudentProgressEvaluator -> progressScore, engagementGrowth,
   |                                sessionConsistency, learningVelocityImprovement
   +--> LearningEffectivenessEvaluator --> effectivenessScore, retention,
                                            knowledgeGrowth, confidenceGrowth
        |
        v
   DecisionEvaluator averages all six scores into decisionQuality
   and turns each evaluator's notes into a ReflectionInsight
```

## Why this engine prepares Continuous Improvement

`ReflectionReport` is a self-contained scorecard: one `decisionQuality`
number, six per-dimension scores, explicit strengths/weaknesses/improvement
opportunities, and a confidence value describing how much to trust the
scorecard itself. Nothing in this engine decides what to change -- that is
deliberately out of scope. Chapter 11H, the Continuous Improvement Engine,
is the consumer that will read `ReflectionReport` (via
`SelfReflectionService#evaluate` or the stored `ReflectionHistory` rows) and
decide how to adjust future recommendation weighting, difficulty policy, or
learning-path generation. Because reflection never mutates state, Chapter
11H can safely read many reflections over time -- current and historical --
without the act of evaluating ever having changed what it is evaluating.

## How Chapter 11H will consume ReflectionReport

Chapter 11H is expected to depend on this chapter's public surface only:

- `SelfReflectionService#evaluate(studentId)` / `#preview(studentId)` for a
  fresh scorecard.
- `ReflectionHistoryService#forStudent(studentId)` /
  `ReflectionHistoryRepository` for trend analysis across many past
  reflections.
- `ReflectionStatisticsService#compute()` for system-wide effectiveness
  trends.
- The four reflection domain events (`ReflectionStartedEvent`,
  `ReflectionGeneratedEvent`, `ReflectionStoredEvent`,
  `ReflectionCompletedEvent`) if it needs to react to a reflection as soon
  as it is produced rather than polling history.

Chapter 11H should never call `DecisionEvaluator` or the six evaluators
directly -- `ReflectionReport` is the only contract it needs, so this
engine's internal scoring logic can evolve without breaking Chapter 11H.

## API surface

```
POST /api/v1/reflection/evaluate        body: { "studentId": <id> }  -> ReflectionDTO (generates and stores)
GET  /api/v1/reflection/student/{id}    -> ReflectionDTO (read-only preview, not stored)
GET  /api/v1/reflection/history/{id}    -> List<ReflectionHistory>
GET  /api/v1/reflection/statistics      -> ReflectionStatistics
```

## What this engine does not do

- Does not call the Prediction Engine, Reasoning Engine, Adaptive Tutor, or
  any neural network directly.
- Does not modify `StudentLearningProfile`, Memory, or the Knowledge Graph.
- Does not regenerate recommendations, learning paths, or difficulty.
- Does not perform tutoring or retrain any model.
- Returns only `ReflectionReport` (mapped to `ReflectionDTO` at the API
  boundary).
