# Chapter 11J: Student Success, Achievements & Unified Intelligence

## Why this exists

The `frontend-phase14-tutor-intelligence-working.zip` upload added two features on top of the
phase11 frontend: `adaptive-learning` (fully backed already -- `TutorController`/`LessonController`/
`InteractionController`/`FeedbackController`/`AdaptationController` all existed and every route
matched) and `tutor-intelligence`, which calls `GET /api/v1/intelligence/{studentId}/student-dashboard`.
That controller did not exist anywhere in the backend, and neither did the two modules its
`UnifiedIntelligenceProfile` type depends on: Student Success (risk scoring + interventions) and
Achievements. This chapter adds all three.

## Student Success (`com.smart.tutor.success`)

Nothing here recomputes mastery/engagement/accuracy -- every number comes from
`LearningAnalyticsService`, `GoalLearningPathService`, `AnalyticsHistoryService`, or
`StudentConceptMasteryRepository`, the same sources the Learning Insights Engine and Academic
Analytics Platform already use.

- `StudentSuccessScoreCalculator` -- 8 metrics (`academicSuccess`, `learningProgress`,
  `engagement`, `consistency`, `completion`, `knowledgeGrowth`, `skillMastery`,
  `overallSuccessIndex`), weighted-averaged from those existing sources. `knowledgeGrowth` compares
  the oldest vs. current `AnalyticsHistory` snapshot; `skillMastery` averages real
  `StudentConceptMastery` rows (falling back to overall mastery if none are tracked yet).
- `StudentRiskAnalyzer` -- five risk categories (`ACADEMIC_PERFORMANCE`, `ENGAGEMENT`,
  `DECLINING_TREND`, `KNOWLEDGE_GAPS`, `GOAL_PROGRESS`), each with a severity and a plain-language
  description. A student is `atRisk` if any indicator is HIGH/CRITICAL, or if two or more fire at
  once.
- `InterventionGenerator` -- maps each risk category to an `InterventionType`
  (`RECOVERY_PLAN`, `MOTIVATION_STRATEGY`, `FOLLOW_UP`, `TUTOR_RECOMMENDATION`, `TEACHER_ALERT`).
  Idempotent: won't create a second intervention for a category that already has one
  `PENDING`/`SCHEDULED`.
- `StudentSuccessController` at `/api/v1/success` -- `dashboard`, `score` (also persists a
  `StudentSuccessScoreHistory` row), `score/history`, `risk`, `interventions`,
  `interventions/generate`. Paths match the frontend's `SUCCESS` domain exactly.

## Achievements (`com.smart.tutor.achievement`)

`AchievementEngine.evaluateAndAward()` checks real milestones -- a concept crossing 90% mastery
(`BADGE`), a completed `LearningGoal` (`MILESTONE`), five or more completed goals
(`CERTIFICATE`) -- against a unique `(student_id, title)` constraint before inserting, so calling
it repeatedly never creates duplicates. `AchievementService.list()` runs the check-and-award pass
and then returns the student's full list. `AchievementController` at `/api/v1/achievements`.

## Unified Intelligence (`com.smart.tutor.intelligence`)

`IntelligenceService.studentDashboard()` is pure composition -- it calls out to eight existing or
newly-added services and does not duplicate any of their logic:

| Field | Source | Reused as-is? |
|---|---|---|
| `academicPerformance` | `service.AnalyticsService#buildStudentDashboard` | Yes -- the same method `StudentFrontendController` already uses |
| `personalization` | `PersonalizationService#preview` | Yes |
| `reflection` | `SelfReflectionService#preview` -> `ReflectionMapper#toDto` | Yes -- same mapper `ReflectionController` uses |
| `knowledgeGaps` | `KnowledgeGapService#preview` -> `KnowledgeGapMapper#toDto` | Yes |
| `risk` / `interventions` | `StudentSuccessService` | New this chapter |
| `achievements` | `AchievementService` | New this chapter |
| `recommendation` | `RecommendationService#preview`, remapped into `UnifiedRecommendation` | Underlying data reused; the aggregate shape is new since nothing else needed it |
| `confidenceScore` | Average of the four modules that carry their own confidence score (personalization, reflection, knowledge gaps, recommendation) | New (simple average) |
| `explanation` | Built from the same four modules' headlines + the recommendation's remaining topics as alternatives | New |

`IntelligenceController` only implements `GET /{studentId}/student-dashboard` -- the endpoint two
real frontend features (`tutor-intelligence` page, `InsightsDashboard`'s linked-out full-profile
view) actually call. `domains.ts` also defines `/profile`, `/tutor-dashboard`, and
`/admin/summary`, but nothing in the frontend calls them, so they were left unimplemented rather
than guessed at.

## Database

Migration `V9__student_success_and_achievements.sql` adds `interventions`,
`student_success_score_history`, and `achievements`. All additive.

## Tests

Unit tests mock exactly one upstream seam per class (`StudentSuccessScoreCalculatorTest`,
`StudentRiskAnalyzerTest`, `InterventionGeneratorTest`, `AchievementEngineTest`), reusing
`com.smart.tutor.insights.InsightsTestFixtures` rather than re-deriving fixtures.
`IntelligenceServiceTest` mocks all eight collaborators to verify the assembly logic in isolation.
`StudentSuccessControllerIT` and `IntelligenceControllerIT` boot the real Spring context against
H2, mocking only the upstream analytics/goal/personalization/reflection/knowledge-gap/
recommendation services -- everything else (repositories, the new success/achievement logic,
persistence) runs for real.
