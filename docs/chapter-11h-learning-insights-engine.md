# Chapter 11H: Learning Insights Engine

## What this is

An aggregation and presentation layer on top of engines that already exist in this codebase.
It does not recompute mastery, engagement, accuracy, goal status, or recommendations -- it reads
those from `LearningAnalyticsService`, `GoalLearningPathService`, `RecommendationService`,
`PersonalizationService`, and `StudentConceptMastery`/`AnalyticsHistory` rows, and turns them into
student-facing and teacher-facing insight products: a personalized report, weak/strong topic
lists, trend and time-window views, goal-achievement and skill-growth summaries, an AI-generated
actionable-insights narrative, a teacher dashboard across many students, caching, and PDF/CSV
export.

Package: `com.smart.tutor.insights` (+ `insights.agent`, `insights.dto`, `insights.export`).
Controller: `com.smart.tutor.controller.LearningInsightsController` at `/api/learning-insights`.
This is a new, separate controller from the existing `/api/insights` (`InsightController`, which
covers knowledge gaps / feedback / misconceptions) -- nothing there changed.

## Why it's built this way

Every one of the 18 requested capabilities already has most of its hard logic living somewhere
else in this codebase:

| Requested capability | Where the underlying computation already lives |
|---|---|
| Student Progress Insights | `LearningAnalyticsService.preview` (mastery/engagement/accuracy/velocity) |
| Weak/Strong Topic Intelligence | `StudentConceptMastery` rows, banded by `TopicInsight.MasteryLevel` |
| Concept Mastery Insights | same `StudentConceptMastery` rows, full breakdown |
| Learning Trend Analysis | `LearningAnalyticsReport.trendAnalysis()` (`LearningAnalyticsTrend`) |
| Time-based Performance Analysis | `AnalyticsHistory` snapshots, rebucketed into 7/30/90-day windows |
| Goal Achievement Insights | `GoalLearningPathService.preview` (`LearningGoal`/`LearningGoalProgress`) |
| Skill Growth Tracking | oldest vs. newest `AnalyticsHistory` snapshot per student |
| Learning Recommendations Integration | `RecommendationService.preview` |
| Personalized Learning Reports | this package's own `InsightsAggregator`, composing all of the above |
| Teacher Insight Dashboard | this package's own `TeacherInsightDashboardBuilder`, over many students' reports |
| AI-generated Actionable Insights | new `ActionableInsightAgent`, reusing the existing `AiAgent`/`LlmGateway`/`PromptTemplateService`/`PromptLibrary` infrastructure with its own prompt (`actionable_insights_system.md`) and a rule-based fallback that never depends on the LLM being reachable |
| Insight Caching | Spring's `@Cacheable`/`@CacheEvict`, reusing the app-wide `CacheManager` already configured in `EducationalIntelligenceConfig` |
| Insight Export (PDF/CSV) | new `InsightExportService` (Apache PDFBox for PDF, hand-written CSV) |
| Insight REST APIs | `LearningInsightsController` |

Nothing here duplicates an existing entity, repository, service, controller, DTO, or business
rule. The only new persistence is `insight_history` / `insight_audit` (migration `V6`), which
record *this module's own* output the same way `AnalyticsHistory`/`AnalyticsAudit` already record
analytics runs -- they don't shadow any existing table.

## Request flow

```
LearningInsightsController
        |
        v
  InsightsService
   buildContext(studentId)  -->  LearningAnalyticsService.preview
                                 GoalLearningPathService.preview
                                 RecommendationService.preview
                                 PersonalizationService.preview
                                 StudentConceptMasteryRepository.findByStudentId
                                 AnalyticsHistoryService.forStudent
                                 ConceptRepository.findAllById   (concept id -> name/subject)
        |
        v
   InsightsContext (read-only bag of the above)
        |
        v
  InsightsAggregator
   WeakTopicAnalyzer / StrongTopicAnalyzer / ConceptMasteryAnalyzer
   LearningTrendAnalyzer / TimeBasedPerformanceAnalyzer
   GoalAchievementAnalyzer / SkillGrowthTracker
   ActionableInsightGenerator (rule-based signals + ActionableInsightAgent narrative)
        |
        v
  PersonalizedLearningReport
```

`preview(studentId)` is `@Cacheable` (cache name `learningInsightsReports`, key = studentId) and
never writes to the database. `generate(studentId)` evicts the cache, rebuilds, and additionally
persists an `InsightHistory` row (headline metrics + weak topics) and an `InsightAudit` row (how
much upstream data was read, whether the AI narrative was used) via `InsightsHistoryService` /
`InsightsAuditService`.

`teacherDashboard(studentIds)` calls `preview` once per requested student (or every student if
`studentIds` is omitted) and folds the resulting reports through `TeacherInsightDashboardBuilder`
into class-wide averages, an at-risk list (mastery &lt; 0.5 or any at-risk goal), and a
top-performers list.

## REST API

All endpoints are under `/api/learning-insights`.

| Method | Path | Returns |
|---|---|---|
| GET | `/report/{studentId}` | Full `PersonalizedLearningReportResponse` (cached) |
| POST | `/report/{studentId}/generate` | Same, persisted to `insight_history`/`insight_audit`, cache evicted first |
| GET | `/progress/{studentId}` | Same report (alias, for "Student Progress Insights") |
| GET | `/weak-topics/{studentId}?limit=5` | `List<TopicInsight>` |
| GET | `/strong-topics/{studentId}?limit=5` | `List<TopicInsight>` |
| GET | `/concept-mastery/{studentId}` | `List<TopicInsight>`, all attempted concepts |
| GET | `/trends/{studentId}` | `LearningTrendInsight` |
| GET | `/time-performance/{studentId}` | `List<TimeWindowPerformance>` (7/30/90 day) |
| GET | `/goals/{studentId}` | `GoalAchievementInsight` |
| GET | `/skill-growth/{studentId}` | `List<SkillGrowthInsight>` |
| GET | `/actionable/{studentId}` | `List<ActionableInsight>` |
| GET | `/teacher-dashboard?studentIds=1,2,3` | `TeacherInsightDashboardResponse` (all students if omitted) |
| GET | `/history/{studentId}` | Past `InsightHistory` rows |
| GET | `/audit?studentId=` | Past `InsightAudit` rows (all recent if omitted) |
| GET | `/metrics` | In-memory counters (`InsightsMetrics`) |
| DELETE | `/cache/{studentId}` | Evicts the cached report for that student |
| GET | `/export/{studentId}/pdf` | `application/pdf` |
| GET | `/export/{studentId}/csv` | `text/csv` |

## Caching

`@EnableCaching` and a dynamic `ConcurrentMapCacheManager` are already configured application-wide
in `EducationalIntelligenceConfig` -- this module does not add another `CacheManager` bean, it just
uses a new cache name (`learningInsightsReports`). No new Spring Boot starter dependency was
needed for this.

## Export

`InsightExportService` renders the same `PersonalizedLearningReport` two ways:

- **PDF** via Apache PDFBox (`org.apache.pdfbox:pdfbox:3.0.3`, added to `pom.xml`), paginating
  automatically if the report doesn't fit on one page.
- **CSV** hand-written (`section,field,value` rows) -- no extra dependency needed.

## Tests

- Unit tests (`src/test/java/com/smart/tutor/insights/`) cover each analyzer in isolation
  (`WeakTopicAnalyzerTest`, `StrongTopicAnalyzerTest`, `LearningTrendAnalyzerTest`,
  `SkillGrowthTrackerTest`, `ConceptMasteryAnalyzerTest`, `GoalAchievementAnalyzerTest`) plus
  `InsightsServiceTest`, which wires a real `InsightsAggregator` against mocked upstream services
  to verify `preview` doesn't persist and `generate` does.
- `InsightsTestFixtures` builds minimal, valid instances of the four upstream result types
  (`LearningAnalyticsReport`, `LearningPathResult`, `RecommendationResult`,
  `PersonalizationProfile`) so tests don't have to stand up those engines.
- `LearningInsightsControllerIT` boots the real Spring context against the H2 `test` profile and
  drives the controller end to end through real repositories/caching/export, mocking only the
  four upstream services (`LearningAnalyticsService`, `GoalLearningPathService`,
  `RecommendationService`, `PersonalizationService`) -- the same "mock exactly the seam, keep
  everything else real" pattern `ReasoningControllerIT` uses.

## Database

Migration `V6__learning_insights.sql` adds two tables:

- `insight_history` -- one row per `generate()` call: headline metrics, weak-topic summary,
  timestamps.
- `insight_audit` -- one row per `generate()` call: how many concept-mastery rows, analytics
  snapshots, and goals were read, and whether the AI narrative was used.

Both are additive; no existing table or column changed.
