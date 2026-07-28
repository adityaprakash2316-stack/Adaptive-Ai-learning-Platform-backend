# Chapter 11B -- Personalization Engine

## Why Personalization is separated from Learning Analytics

Learning Analytics (Chapter 11A) answers "how is this student doing" -- mastery,
engagement, accuracy, velocity, confidence, retention, expressed as scores, trends,
and insights over the student's full history. Personalization answers a different
question: "how does this student like to learn." It reads the analytics report as
one input among several (alongside the student's learning profile, tutor sessions,
interactions, feedback, adaptations, and behavior timeline) and turns those signals
into a set of stable preference dimensions -- learning style, pace, session length,
difficulty, explanation style, example type, revision frequency, assessment style,
interaction style, and motivation pattern.

Keeping the two engines separate keeps each one single-purpose: Analytics never
has to know what a "preference" is, and Personalization never has to recompute
mastery or engagement math -- it just asks Chapter 11A for the report and reads
the bands and insight count off it (via `LearningAnalyticsService#preview`, the
same read-only entry point Chapter 11A's own dashboard endpoints use).

## Why Personalization does not recommend content

A `PersonalizationProfile` says a student prefers a moderate pace, a project-based
learning style, and weekly revision. It does not say which lesson, path, or resource
to serve next -- that requires knowledge-graph state, curriculum sequencing, and
prerequisite tracking that belongs to the Recommendation Engine (Chapter 11C), not
to a profile-building step. Mixing the two would couple a slow-changing preference
model to fast-changing content availability, and would make the profile impossible
to test in isolation from the content catalog.

## Why Personalization only creates a learner profile

The engine's contract is intentionally narrow: given a student's history, produce
one `PersonalizationProfile` and stop. No learning-path generation, no difficulty
adaptation, no tutoring, no reasoning, no neural networks. This mirrors the same
single-responsibility discipline the brief enforced on Chapter 11A -- a report (or
here, a profile) is a pure read-model of history, safe to regenerate at any time
via `preview`, and only persisted as a new row when `generate` is explicitly called.

## Package layout

```
personalization/
  PersonalizationEngine.java            orchestrates PersonalizationManager
  PersonalizationService.java           builds context from repositories + analytics, persists, publishes events
  PersonalizationManager.java           delegates to PersonalizationAnalyzer
  PersonalizationAnalyzer.java          coordinates the five sub-analyzers, derives difficulty, preferences, insights
  PersonalizationContext.java           immutable snapshot of all allowed inputs
  PersonalizationProfile.java           terminal output record
  PersonalizationResult.java            internal aggregate of sub-analyzer results
  PersonalizationSummary.java           headline + highlights
  PersonalizationInsight.java           typed observation about the student
  PersonalizationPreference.java        one preference dimension + confidence + rationale
  PersonalizationConfidence.java        0..1 value + LOW/MEDIUM/HIGH band
  LearningStyleAnalyzer.java            VISUAL / TEXTUAL / INTERACTIVE / PROJECT_BASED / EXAMPLE_DRIVEN
  StudyPatternAnalyzer.java             time-of-day, frequency, duration, consistency
  PacePreferenceAnalyzer.java           FAST / MODERATE / SLOW
  RevisionPreferenceAnalyzer.java       IMMEDIATE / WEEKLY / PERIODIC
  InteractionPreferenceAnalyzer.java    interaction style, explanation style, assessment style, motivation pattern
  PersonalizationFactory.java           assembles PersonalizationProfile from context + outcome
  PersonalizationMapper.java            profile -> PersonalizationDTO
  PersonalizationHistoryService.java    persists/reads PersonalizationHistory
  PersonalizationAuditService.java      persists/reads PersonalizationAudit
  PersonalizationMetrics.java           in-memory running totals
  PersonalizationMetricsService.java    read facade over PersonalizationMetrics
  PersonalizationStatistics.java        aggregate statistics record
  PersonalizationStatisticsService.java computes PersonalizationStatistics from history repository
  dto/PersonalizationDTO.java
  dto/PersonalizationGenerateRequest.java
  event/PersonalizationStartedEvent.java
  event/PersonalizationProfileGeneratedEvent.java
  event/PersonalizationStoredEvent.java
  event/PersonalizationCompletedEvent.java
  event/PersonalizationEventPublisher.java
```

`PersonalizationHistory` and `PersonalizationAudit` live in `com.smart.tutor.model`
and `PersonalizationHistoryRepository` / `PersonalizationAuditRepository` in
`com.smart.tutor.repository`, matching every other chapter's flat model/repository
placement. `PersonalizationController` lives in `com.smart.tutor.controller`
alongside `LearningAnalyticsController`.

## Architecture diagram

```
                         ┌─────────────────────────┐
                         │  LearningAnalyticsService │
                         │   #preview(studentId)     │
                         └────────────┬─────────────┘
                                      │ LearningAnalyticsReport
                                      ▼
StudentLearningProfile ──┐  ┌──────────────────────────┐
TutorHistory ─────────────┼─▶│  PersonalizationService   │
InteractionHistory ───────┤  │  (buildContext)           │
FeedbackHistory ──────────┤  └────────────┬──────────────┘
AdaptationHistory ─────────┤               │ PersonalizationContext
StudentBehavior ──────────┘               ▼
                         ┌──────────────────────────┐
                         │   PersonalizationEngine    │
                         │  -> PersonalizationManager  │
                         │  -> PersonalizationAnalyzer  │
                         └────────────┬───────────────┘
                                      │ PersonalizationResult
                                      ▼
                         ┌──────────────────────────┐
                         │   PersonalizationFactory   │
                         └────────────┬───────────────┘
                                      │ PersonalizationProfile
                                      ▼
                    ┌─────────────────┴─────────────────┐
                    ▼                                    ▼
        PersonalizationHistoryService          PersonalizationAuditService
                    │                                    │
                    ▼                                    ▼
          personalization_history table       personalization_audit table
```

## Sequence diagram -- `POST /api/v1/personalization/generate`

```
Client -> PersonalizationController#generate
  PersonalizationController -> PersonalizationService#generate(studentId)
    PersonalizationService -> PersonalizationEventPublisher#publishStarted
    PersonalizationService -> LearningAnalyticsService#preview(studentId)
    PersonalizationService -> [6 repositories]#findByStudentId...
    PersonalizationService -> PersonalizationContext#from(...)
    PersonalizationService -> PersonalizationEngine#generate(context)
      PersonalizationEngine -> PersonalizationManager#process(context)
        PersonalizationManager -> PersonalizationAnalyzer#analyze(context)
          PersonalizationAnalyzer -> LearningStyleAnalyzer#analyze
          PersonalizationAnalyzer -> StudyPatternAnalyzer#analyze
          PersonalizationAnalyzer -> PacePreferenceAnalyzer#analyze
          PersonalizationAnalyzer -> RevisionPreferenceAnalyzer#analyze
          PersonalizationAnalyzer -> InteractionPreferenceAnalyzer#analyze
    PersonalizationService -> PersonalizationFactory#build(studentId, context, outcome)
    PersonalizationService -> PersonalizationEventPublisher#publishProfileGenerated
    PersonalizationService -> PersonalizationHistoryService#record(profile)
    PersonalizationService -> PersonalizationAuditService#record(profileId, context, result)
    PersonalizationService -> PersonalizationEventPublisher#publishStored
    PersonalizationService -> PersonalizationMetrics#recordProfileGenerated
    PersonalizationService -> PersonalizationEventPublisher#publishCompleted
  PersonalizationController -> PersonalizationMapper#toDto(profile)
Client <- PersonalizationDTO
```

## Package diagram

```
com.smart.tutor.personalization
  ├── dto
  ├── event
  └── (core classes)

com.smart.tutor.model         (+ PersonalizationHistory, PersonalizationAudit)
com.smart.tutor.repository    (+ PersonalizationHistoryRepository, PersonalizationAuditRepository)
com.smart.tutor.controller    (+ PersonalizationController)
com.smart.tutor.analytics     (read-only dependency, via LearningAnalyticsService#preview)
```

## Personalization pipeline diagram

```
PersonalizationContext
   │
   ├── LearningStyleAnalyzer ───────┐
   ├── StudyPatternAnalyzer ────────┤
   ├── PacePreferenceAnalyzer ──────┼──▶ PersonalizationAnalyzer ──▶ PersonalizationResult
   ├── RevisionPreferenceAnalyzer ──┤        (difficulty, preferences, insights)
   └── InteractionPreferenceAnalyzer┘
                                              │
                                              ▼
                                   PersonalizationFactory
                                              │
                                              ▼
                                   PersonalizationProfile
```

## Learning style evolution diagram

Each `generate` call writes one immutable `PersonalizationHistory` row keyed by a
fresh `profileId` (`personalization-{studentId}-{epochMillis}`), so a student's
learning-style label over time is simply the ordered sequence of
`learning_style` values in `personalization_history` for that `student_id`:

```
generate() @ t1  ->  VISUAL      (low confidence, few interactions)
generate() @ t2  ->  VISUAL      (medium confidence)
generate() @ t3  ->  INTERACTIVE (student shifted toward quiz-heavy sessions)
generate() @ t4  ->  INTERACTIVE (high confidence, consistent pattern)
```

`GET /api/v1/personalization/student/{studentId}` returns this row sequence
directly, so a caller can chart learning-style (or pace, or revision frequency)
drift over time without any extra aggregation endpoint.

## How Chapter 11C (Recommendation Engine) will consume PersonalizationProfile

Chapter 11C is expected to call `PersonalizationService#preview(studentId)` (or
read the latest `PersonalizationHistory` row) the same way Personalization itself
calls `LearningAnalyticsService#preview` -- read-only, no direct repository access
into Personalization's own tables. The fields a recommender needs are already
flat strings/ints on `PersonalizationProfile`/`PersonalizationDTO`
(`preferredPace`, `preferredDifficulty`, `preferredExplanationStyle`,
`preferredExampleType`, `preferredInteractionStyle`, `preferredAssessmentStyle`,
`preferredRevisionFrequency`, `motivationPattern`, `preferredSessionDurationMinutes`),
so a recommendation engine can filter/rank content candidates against them without
needing to understand any of Personalization's internal analyzer types.
