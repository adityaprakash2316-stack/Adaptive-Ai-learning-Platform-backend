# Chapter 11C -- Recommendation Engine

## Why the Recommendation Engine is separated from Personalization

Personalization (Chapter 11B) answers "how does this student like to learn" and
stops there -- a `PersonalizationProfile` is a slow-changing preference model
with no notion of specific topics, exercises, or resources. The Recommendation
Engine answers a different question: "given how this student learns and how
they are doing, what should they do next." It reads both the analytics report
and the personalization profile as inputs, alongside the student's raw history,
and turns those signals into concrete, actionable items -- topics, practice,
revision, and resources -- with a score, a confidence, and a reason attached to
each one.

Keeping the two engines separate means Personalization never has to know what
a "recommendation" looks like, and the Recommendation Engine never has to
recompute learning-style, pace, or mastery math -- it just asks Chapter 11A and
Chapter 11B for their read-only previews and reads flat fields off the results.

## Why recommendations are generated from analytics and personalization

`RecommendationContext` is built exclusively from `LearningAnalyticsReport`
(via `LearningAnalyticsService#preview`), `PersonalizationProfile` (via
`PersonalizationService#preview`), `StudentLearningProfile`, and the four raw
history repositories (`TutorHistory`, `InteractionHistory`, `FeedbackHistory`,
`AdaptationHistory`). It never calls the Prediction Engine, Reasoning Engine,
Strategy Selection, Execution Planning, the Adaptive Tutor, a Knowledge Gap
Engine, a Difficulty Adaptation Engine, or any neural-network component. This
keeps the recommender a pure function of "what analytics and personalization
already know," so it can be regenerated at any time without side effects on
any upstream engine.

## Why recommendations do not modify student data

`RecommendationService#generate` reads from every allowed repository and
writes only to `recommendation_history`, `recommendation_audit`, and the
in-memory `RecommendationMetrics` counters. It never updates
`StudentLearningProfile`, Memory, or the Knowledge Graph, never detects
knowledge gaps, never adapts lesson difficulty, never generates a learning
path, and never performs tutoring. `RecommendationResult` is the sole output
type, and it is a pure read-model -- safe to preview via
`RecommendationService#preview` with zero persistence, and only written as a
new history/audit row when `generate` is explicitly called.

## Package layout

```
recommendation/
  RecommendationEngine.java              orchestrates RecommendationManager
  RecommendationService.java             builds context from repositories + analytics + personalization, persists, publishes events
  RecommendationManager.java             delegates to RecommendationAnalyzer
  RecommendationAnalyzer.java            coordinates the four generators, derives overall score/confidence/reasons
  RecommendationContext.java             immutable snapshot of all allowed inputs
  RecommendationResult.java              terminal output record
  RecommendationProfile.java             internal aggregate of generator results
  RecommendationSummary.java             headline + highlights
  RecommendationScore.java               0..1 value + LOW/MEDIUM/HIGH band
  RecommendationConfidence.java          0..1 value + LOW/MEDIUM/HIGH band
  RecommendationReason.java              category + code + description
  RecommendationCategory.java            TOPIC / PRACTICE / REVISION / RESOURCE
  TopicRecommendationGenerator.java      next concept / revision topic / advanced topic
  PracticeRecommendationGenerator.java   coding challenge / practice exercise / revision exercise / mini project
  RevisionRecommendationGenerator.java   revision schedule / practice frequency
  ResourceRecommendationGenerator.java   notes / examples / reference material / video / article
  RecommendationFactory.java             assembles RecommendationResult from context + outcome
  RecommendationMapper.java              result -> RecommendationDTO
  RecommendationHistoryService.java      persists/reads RecommendationHistory
  RecommendationAuditService.java        persists/reads RecommendationAudit
  RecommendationMetrics.java             in-memory running totals
  RecommendationMetricsService.java      read facade over RecommendationMetrics
  RecommendationStatistics.java          aggregate statistics record
  RecommendationStatisticsService.java   computes RecommendationStatistics from history repository
  dto/RecommendationDTO.java
  dto/RecommendationGenerateRequest.java
  event/RecommendationStartedEvent.java
  event/RecommendationGeneratedEvent.java
  event/RecommendationStoredEvent.java
  event/RecommendationCompletedEvent.java
  event/RecommendationEventPublisher.java
```

`RecommendationHistory` and `RecommendationAudit` live in
`com.smart.tutor.model` and `RecommendationHistoryRepository` /
`RecommendationAuditRepository` in `com.smart.tutor.repository`, matching
every other chapter's flat model/repository placement.
`RecommendationController` lives in `com.smart.tutor.controller`.

## Architecture diagram

```
                         ┌───────────────────────────┐   ┌───────────────────────────┐
                         │  LearningAnalyticsService  │   │   PersonalizationService   │
                         │    #preview(studentId)     │   │    #preview(studentId)     │
                         └────────────┬───────────────┘   └────────────┬───────────────┘
                                      │ LearningAnalyticsReport         │ PersonalizationProfile
                                      ▼                                 ▼
StudentLearningProfile ──┐  ┌────────────────────────────────────────────┐
TutorHistory ─────────────┼─▶│           RecommendationService            │
InteractionHistory ───────┤  │              (buildContext)                │
FeedbackHistory ──────────┤  └───────────────────────┬────────────────────┘
AdaptationHistory ────────┘                          │ RecommendationContext
                                                       ▼
                                       ┌───────────────────────────┐
                                       │    RecommendationEngine    │
                                       │  -> RecommendationManager   │
                                       │  -> RecommendationAnalyzer  │
                                       └────────────┬────────────────┘
                                                    │ RecommendationProfile
                                                    ▼
                                       ┌───────────────────────────┐
                                       │    RecommendationFactory   │
                                       └────────────┬────────────────┘
                                                    │ RecommendationResult
                                                    ▼
                                 ┌───────────────────┴────────────────────┐
                                 ▼                                        ▼
                    RecommendationHistoryService              RecommendationAuditService
                                 │                                        │
                                 ▼                                        ▼
                    recommendation_history table              recommendation_audit table
```

## Sequence diagram -- `POST /api/v1/recommendation/generate`

```
Client -> RecommendationController#generate
  RecommendationController -> RecommendationService#generate(studentId)
    RecommendationService -> RecommendationEventPublisher#publishStarted
    RecommendationService -> LearningAnalyticsService#preview(studentId)
    RecommendationService -> PersonalizationService#preview(studentId)
    RecommendationService -> [5 repositories]#findByStudentId...
    RecommendationService -> RecommendationContext#from(...)
    RecommendationService -> RecommendationEngine#generate(context)
      RecommendationEngine -> RecommendationManager#process(context)
        RecommendationManager -> RecommendationAnalyzer#analyze(context)
          RecommendationAnalyzer -> TopicRecommendationGenerator#generate
          RecommendationAnalyzer -> PracticeRecommendationGenerator#generate
          RecommendationAnalyzer -> RevisionRecommendationGenerator#generate
          RecommendationAnalyzer -> ResourceRecommendationGenerator#generate
    RecommendationService -> RecommendationFactory#build(studentId, context, outcome)
    RecommendationService -> RecommendationEventPublisher#publishGenerated
    RecommendationService -> RecommendationHistoryService#record(result)
    RecommendationService -> RecommendationAuditService#record(recommendationId, context, profile)
    RecommendationService -> RecommendationEventPublisher#publishStored
    RecommendationService -> RecommendationMetrics#recordRecommendationGenerated
    RecommendationService -> RecommendationEventPublisher#publishCompleted
  RecommendationController -> RecommendationMapper#toDto(result)
Client <- RecommendationDTO
```

## Package diagram

```
com.smart.tutor.recommendation
  ├── dto
  ├── event
  └── (core classes)

com.smart.tutor.model         (+ RecommendationHistory, RecommendationAudit)
com.smart.tutor.repository    (+ RecommendationHistoryRepository, RecommendationAuditRepository)
com.smart.tutor.controller    (+ RecommendationController)
com.smart.tutor.analytics       (read-only dependency, via LearningAnalyticsService#preview)
com.smart.tutor.personalization (read-only dependency, via PersonalizationService#preview)
```

## Recommendation pipeline diagram

```
RecommendationContext
   │
   ├── TopicRecommendationGenerator ────┐
   ├── PracticeRecommendationGenerator ──┤
   ├── RevisionRecommendationGenerator ──┼──▶ RecommendationAnalyzer ──▶ RecommendationProfile
   └── ResourceRecommendationGenerator ──┘        (overall score, confidence, reasons)
                                              │
                                              ▼
                                   RecommendationFactory
                                              │
                                              ▼
                                   RecommendationResult
```

## Recommendation decision flow

```
weak concepts present?          -> REVISION_TOPIC items, score 0.8
no weak/strong concepts?        -> NEXT_CONCEPT fallback, score 0.5
mastery HIGH and accuracy HIGH? -> ADVANCED_TOPIC items, score 0.65

accuracy band LOW?              -> PRACTICE_EXERCISE (foundational), score 0.85
average hint usage > 2.0?       -> REVISION_EXERCISE (hint reduction), score 0.7
mastery HIGH or accuracy HIGH?  -> CODING_CHALLENGE, score 0.75
learning style PROJECT_BASED?   -> MINI_PROJECT, score 0.6

engagement band LOW?            -> REVISION_SCHEDULE = DAILY, score 0.8
else                             -> REVISION_SCHEDULE from preferred revision frequency, score 0.55
study frequency <= 0?           -> PRACTICE_FREQUENCY = GET_STARTED, score 0.7
study frequency < 2.0?          -> PRACTICE_FREQUENCY = INCREASE_FREQUENCY, score 0.7
else                             -> PRACTICE_FREQUENCY = MAINTAIN_FREQUENCY, score 0.45

learning style VISUAL/TEXTUAL/PROJECT_BASED/EXAMPLE_DRIVEN -> matching resource type
accuracy band LOW?              -> additional ARTICLE resource, score 0.6

overall score/confidence        -> averaged across the four generator results
priority                         -> derived from overall score band (LOW/MEDIUM/HIGH)
```

## How Chapter 11D (Knowledge Gap Detection Engine) will use RecommendationResult

Chapter 11D is expected to call `RecommendationService#preview(studentId)` (or
read the latest `RecommendationHistory` row) the same read-only way the
Recommendation Engine itself calls `LearningAnalyticsService#preview` and
`PersonalizationService#preview` -- no direct repository access into
Recommendation's own tables. `RecommendationResult`/`RecommendationDTO` already
expose flat, typed fields a gap-detection engine can consume without touching
any internal generator type: `recommendedTopics` (with each item's `topic` and
`reason`), `recommendedPractice`, `recommendedRevision`, `recommendedResources`,
`priority`, `score`/`confidence` bands, and `reasons`. A knowledge-gap detector
can cross-reference `recommendedTopics` entries of type `REVISION_TOPIC` against
its own gap analysis without needing to understand how the Recommendation
Engine derived them.
