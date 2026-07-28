# Phase 5 -- Educational Intelligence Integration Engine

## Why an integration engine exists at all

By the end of Chapter 11G the backend has seven independent educational
engines, each with its own `preview` entry point and its own report shape:
`LearningAnalyticsReport`, `PersonalizationProfile`, `KnowledgeGapReport`,
`RecommendationResult`, `DifficultyProfile`, `LearningPathResult`, and
`ReflectionReport`. Nothing in the backend combines them. A downstream
consumer that wants "the whole picture" for a student would otherwise have
to call all seven services itself, know how to reconcile their `studentId`s,
and invent its own notion of an overall score -- once per consumer.

The Educational Intelligence Integration Engine removes that duplication.
It has exactly one job: call the seven `preview` methods, verify they agree
on which student they describe, and combine their already-computed signals
into one `EducationalIntelligenceProfile` using simple, auditable arithmetic
(weighted averages and threshold bands). It is explicitly **not** a machine
learning component -- there is no training, no inference, and no model
weights anywhere in this package. Every number in the profile is either
copied straight from an upstream engine or produced by a documented formula
in `EducationalIntelligencePolicy` that a person can recompute by hand.

## Why it only ever reads

Just like `SelfReflectionService` (Chapter 11G), `EducationalIntelligenceBuilder`
calls only the read-only `preview(studentId)` method on each upstream
service -- never `generate`/`evaluate`/`build`. That means computing an
educational intelligence profile never creates a new history row in
analytics, personalization, knowledge gap, recommendation, difficulty, or
learning path. The only state this engine ever writes is its own
`educational_intelligence_history` table, via `EducationalIntelligenceHistoryService`,
and only when `EducationalIntelligenceService#build` is called explicitly
(`POST /build/{studentId}`). `GET` requests (`preview`, `summaryForStudent`,
`historyForStudent`) never write anything.

## How a profile is assembled

1. **`EducationalIntelligenceBuilder`** (service package) calls the seven
   upstream `preview` methods and packages their results into an
   `EducationalIntelligenceContext` -- pure collection, no interpretation.
2. **`EducationalIntelligenceValidator`** checks that every report's own
   `studentId` matches the `studentId` the context was built for. If any
   upstream source disagrees, it throws
   `EducationalIntelligenceValidationException` and nothing is built or
   persisted.
3. **`EducationalIntelligencePolicy`** computes a single `EducationalScore`
   (0..1) as a weighted average of six signals -- learning velocity (25%),
   personalization confidence (10%), knowledge-gap health, i.e.
   `1 - severity` (20%), recommendation score (15%), difficulty challenge
   score (10%), and reflection score (20%) -- and derives a
   `LearningReadiness` (`NOT_READY` / `DEVELOPING` / `READY` / `ADVANCED`)
   from threshold bands on that score. A protective rule caps readiness at
   `DEVELOPING` whenever knowledge-gap severity is in the `HIGH` band,
   regardless of how strong every other signal looks -- building on missing
   foundations is exactly what Chapter 11D exists to warn against.
4. **`EducationalProfileBuilder`** uses the policy's outputs to build the
   score, readiness, and `EducationalIntelligenceMetadata` (which upstream
   report ids contributed, and a confidence-completeness ratio: the
   fraction of the five confidence-bearing upstream signals that are above
   `LOW` confidence).
5. **`EducationalSummaryBuilder`** builds one `EducationalIntelligenceSummary`
   by restating each upstream engine's own headline plus the combined score
   and readiness -- it never invents new insight.
6. **`EducationalIntelligenceFactory`** orchestrates steps 2-5 and returns
   the final immutable `EducationalIntelligenceProfile`.
7. **`EducationalIntelligenceServiceImpl`** wraps the factory for the public
   API: `build` additionally persists a history row
   (`EducationalIntelligenceHistoryService`), records metrics
   (`EducationalIntelligenceMetrics`), and publishes an
   `EducationalProfileCreatedEvent` (first profile for a student) or
   `EducationalProfileUpdatedEvent` (subsequent profiles), followed by an
   `EducationalSummaryGeneratedEvent`. `preview` and `summaryForStudent`
   compute the same profile but skip persistence and events entirely.

## The contract with the Python ML backend

`EducationalIntelligenceProfile` -- and its API shape, `EducationalIntelligenceDTO`
-- is the hand-off point between this Spring Boot backend and the future
Python ML backend. Every field is traceable:

- `learningAnalytics`, `personalizationProfile`, `knowledgeGapProfile`,
  `difficultyProfile`, `learningPath` are the exact objects the upstream
  engines produced.
- `recommendationSummary` and `reflectionSummary` are the summary views of
  the upstream `RecommendationResult` and `ReflectionReport` (the full
  results are already reachable through their own APIs; embedding just the
  summary keeps the integrated profile from ballooning into a duplicate of
  every upstream engine's full output).
- `educationalScore` / `learningReadiness` are the only genuinely *derived*
  fields, and both come from the auditable policy described above.
- `metadata.sourceProfileIds` lets any consumer -- including a Python model
  -- look up the exact upstream report a given profile was built from.

Because nothing here performs inference, the Python ML backend remains free
to train and serve models against this profile without this engine ever
needing to know what those models do.

## Architecture diagram

```
Student
  |
  v
LearningAnalyticsService.preview -----------\
PersonalizationService.preview ---------------\
KnowledgeGapService.preview ---------------------\
RecommendationService.preview ---------------------> EducationalIntelligenceBuilder
DifficultyAdaptationService.preview --------------/          |
GoalLearningPathService.preview ------------------/           v
SelfReflectionService.preview -------------------/   EducationalIntelligenceContext
                                                                |
                                                                v
                                                EducationalIntelligenceValidator
                                                                |
                                                                v
                                                  EducationalIntelligencePolicy
                                                     (score + readiness)
                                                                |
                                          EducationalProfileBuilder / EducationalSummaryBuilder
                                                                |
                                                                v
                                                  EducationalIntelligenceFactory
                                                                |
                                                                v
                                                  EducationalIntelligenceProfile
                                                       /         |          \
                                                      v          v           v
                                    EducationalIntelligenceHistoryService  Metrics  Events
                                          (educational_intelligence_history)
```

## Class diagram (key collaborators)

```
EducationalIntelligenceController
        |
        v
EducationalIntelligenceService (interface)
        ^
        |
EducationalIntelligenceServiceImpl
        |-- uses --> EducationalIntelligenceBuilder --> (7 upstream *Service classes)
        |-- uses --> EducationalIntelligenceFactory
        |               |-- uses --> EducationalIntelligenceValidator
        |               |-- uses --> EducationalProfileBuilder --> EducationalIntelligencePolicy
        |               |-- uses --> EducationalSummaryBuilder
        |-- uses --> EducationalIntelligenceHistoryService --> EducationalIntelligenceHistoryRepository
        |-- uses --> EducationalIntelligenceMetrics
        |-- uses --> EducationalIntelligenceEventPublisher --> (Created/Updated/SummaryGenerated)Event

EducationalIntelligenceMapper: EducationalIntelligenceProfile -> EducationalIntelligenceDTO
EducationalIntelligenceStatisticsService: EducationalIntelligenceHistoryRepository -> EducationalIntelligenceStatistics
```

## Sequence diagram -- `POST /build/{studentId}`

```
Client -> Controller: POST /build/{studentId}
Controller -> Service: build(studentId)
Service -> HistoryService: hasHistory(studentId) / latestForStudent(studentId)
Service -> Builder: buildContext(studentId)
Builder -> LearningAnalyticsService: preview(studentId)
Builder -> PersonalizationService: preview(studentId)
Builder -> KnowledgeGapService: preview(studentId)
Builder -> RecommendationService: preview(studentId)
Builder -> DifficultyAdaptationService: preview(studentId)
Builder -> GoalLearningPathService: preview(studentId)
Builder -> SelfReflectionService: preview(studentId)
Builder --> Service: EducationalIntelligenceContext
Service -> Factory: build(studentId, context)
Factory -> Validator: validate(context)
Factory -> ProfileBuilder: buildScore/buildReadiness/buildMetadata
Factory -> SummaryBuilder: build(context, score, readiness)
Factory --> Service: EducationalIntelligenceProfile
Service -> HistoryService: record(profile)
Service -> Metrics: recordProfileBuilt(profile, firstForStudent)
Service -> EventPublisher: publishCreated|publishUpdated + publishSummaryGenerated
Service --> Controller: EducationalIntelligenceProfile
Controller -> Mapper: toDto(profile)
Controller --> Client: 201 Created, EducationalIntelligenceDTO
```

## Educational intelligence flow / integration diagram

```
11A Learning Analytics  -----\
11B Personalization     ------\
11C Recommendation      -------\                       +-----------------------------+
11D Knowledge Gap       --------> preview() fan-out --> | Educational Intelligence    | --> EducationalIntelligenceProfile --> (future) Python ML backend
11E Difficulty Adapt.   -------/                        | Integration Engine (Ph. 5)  |
11F Learning Path       ------/                         +-----------------------------+
11G Self Reflection     -----/                                     |
                                                                     v
                                                     educational_intelligence_history
                                                     (Educational Profiles / History / Snapshots)
```

## API summary

| Method | Path | Behavior |
| --- | --- | --- |
| `POST` | `/api/v1/educational-intelligence/build/{studentId}` | Builds, persists, records metrics, publishes events. Returns `201`. |
| `GET` | `/api/v1/educational-intelligence/{studentId}` | Fresh, read-only profile (`preview`). Returns `200`. |
| `GET` | `/api/v1/educational-intelligence/history/{studentId}` | All persisted snapshots for a student, most recent first. |
| `GET` | `/api/v1/educational-intelligence/summary/{studentId}` | Just the aggregated headline/highlights of a fresh profile. |

`EducationalIntelligenceValidationException` is translated to `422
Unprocessable Entity` by the controller's `@ExceptionHandler`.

## What this chapter deliberately does not do

- It does not implement neural networks, inference, or any ML algorithm --
  `EducationalIntelligencePolicy` is plain, documented arithmetic.
- It does not duplicate Recommendation, Reflection, Learning Path, Knowledge
  Gap, Analytics, or Personalization logic -- it only reads their `preview`
  outputs.
- It does not decide what a student should do next -- that remains the
  Learning Path and Recommendation engines' responsibility.

This completes Phase 5. Phase 6 (the Python ML backend integration) should
begin only after this chapter is reviewed and approved.
