# Chapter 11I: Academic Analytics Platform

## What this is

Institution-wide analytics (student -> classroom -> course -> institution, plus teacher and
real-time views) built on top of the per-student `com.smart.tutor.analytics` package and the
Learning Insights Engine's neighboring services. Package: `com.smart.tutor.academicanalytics`
(+ `.export`). Controller: `AcademicAnalyticsController` at `/api/academic-analytics`.

## A structural note before anything else

This codebase's data model is single-tutor and per-student: `Student`, `Concept`,
`TutoringSession`. There was no `Course`, `Classroom`, `Institution`, `Teacher`, or `Attendance`
concept anywhere -- so "Course/Classroom/Institution/Attendance Analytics" could not be built by
extending something that already existed. Five small entities were added to make those real
rather than faked:

- `Institution` (name, type, timezone)
- `Course` (title, subject, belongs to an institution)
- `Classroom` (name, belongs to a course, has a `teacherName` -- there is no teacher-account
  system in this codebase, so "Teacher Analytics" resolves by that name string, not a login)
- `Enrollment` (student <-> classroom)
- `AttendanceRecord` (student, classroom, date, present/absent, minutes)

Migration `V7__academic_analytics_platform.sql`. Everything else in this chapter reads from these
five tables plus data the platform already had.

## Why it's built this way

| Requested capability | How it's implemented, and what it reuses |
|---|---|
| Academic KPI Engine | `AcademicKpiEngine` -- averages `LearningAnalyticsService.preview()` results across a resolved student list. No mastery/engagement/accuracy math is recomputed. |
| Student Analytics | Not a new service at all -- `GET /student/{id}` calls `LearningAnalyticsService.preview()` directly. |
| Teacher / Classroom / Course / Institution Analytics | `AcademicAnalyticsService` resolves each scope to a student-ID list (via `Enrollment`/`Classroom`/`Course`) and hands that list to the same underlying analyzers -- one resolution step, not four separate implementations. |
| Performance Distribution | `PerformanceDistributionAnalyzer` -- buckets `LearningAnalyticsService.preview()` mastery values into 5 bands + median/stddev. |
| Attendance Analytics | `AttendanceAnalyticsService` -- reads the new `AttendanceRecord` table, computes rate and flags chronic absence (&lt;60%). |
| Engagement Analytics | Already part of `AcademicKpiSet.averageEngagement()` (from `LearningAnalyticsService`) -- not a separate module. |
| Learning Outcome Analytics | `LearningOutcomeAnalyticsService` -- aggregates `GoalLearningPathService.preview()` goal statuses across the group. |
| Historical Analytics | `HistoricalAnalyticsService` -- rebuckets `AnalyticsHistoryService.forStudent()` snapshots into weekly points across the group. |
| Predictive Educational Analytics | `PredictiveEducationalAnalyticsService` -- ordinary-least-squares slope over the weekly history points, projected 30 days out; per-student at-risk prediction reuses `LearningAnalyticsReport.trendAnalysis()`'s DECLINING direction. Deliberately statistical and self-contained -- it does not call the external ML `PredictionService`/`PredictionClient`, so this endpoint doesn't depend on that service being reachable. |
| Real-time Analytics Dashboard | `realTimeClassroomDashboard()` / `realTimeInstitutionDashboard()` -- the same report-building path, just not behind `@Cacheable`, so every call is a fresh pull. |
| Export APIs | `AcademicAnalyticsExportService` -- same PDFBox/hand-written-CSV pattern as the Learning Insights Engine's exporter, no new dependency. |
| Insight/KPI REST APIs | `AcademicAnalyticsController`. |

## Request flow

```
AcademicAnalyticsController
        |
        v
  AcademicAnalyticsService
   resolve scope -> List<studentId>   (via ClassroomRepository/CourseRepository/EnrollmentRepository)
        |
        +--> AcademicKpiEngine.compute(studentIds)                    [LearningAnalyticsService]
        +--> PerformanceDistributionAnalyzer.analyze(studentIds)      [LearningAnalyticsService]
        +--> AttendanceAnalyticsService.analyze(classroomId(s))       [AttendanceRecordRepository]
        +--> LearningOutcomeAnalyticsService.analyze(studentIds)      [GoalLearningPathService]
        +--> HistoricalAnalyticsService.analyze(studentIds)           [AnalyticsHistoryService]
        +--> PredictiveEducationalAnalyticsService.analyze(studentIds)[AnalyticsHistoryService + LearningAnalyticsService]
        |
        v
  AcademicAnalyticsReport
```

`classroomReport` / `courseReport` / `institutionReport` / `teacherReport` are each `@Cacheable`
(cache `academicAnalyticsReports`, reusing the same app-wide `CacheManager` the Learning Insights
Engine uses -- no new cache config). The `realTime*` variants skip the cache entirely.

## REST API

All endpoints are under `/api/academic-analytics`.

| Method | Path | Returns |
|---|---|---|
| GET | `/student/{studentId}` | `LearningAnalyticsReport` (direct passthrough, zero new logic) |
| GET | `/classroom/{classroomId}` | Full `AcademicAnalyticsReport` (cached) |
| GET | `/course/{courseId}` | Full `AcademicAnalyticsReport` (cached) |
| GET | `/institution/{institutionId}` | Full `AcademicAnalyticsReport` (cached) |
| GET | `/teacher?teacherName=` | Full `AcademicAnalyticsReport` (cached) |
| GET | `/classroom/{classroomId}/kpis` | `AcademicKpiSet` only |
| GET | `/realtime/classroom/{classroomId}` | Uncached `AcademicAnalyticsReport` |
| GET | `/realtime/institution/{institutionId}` | Uncached `AcademicAnalyticsReport` |
| POST | `/classroom/{classroomId}/snapshot` | Persists an `AcademicAnalyticsSnapshot` row |
| POST | `/institution/{institutionId}/snapshot` | Persists an `AcademicAnalyticsSnapshot` row |
| GET | `/snapshots?scopeType=&scopeId=` | Past snapshots (all recent if `scopeType` omitted) |
| GET | `/export/classroom/{id}/pdf` \| `/csv` | File download |
| GET | `/export/institution/{id}/pdf` \| `/csv` | File download |

## Tests

Unit tests mock exactly one upstream seam each (`AcademicKpiEngineTest`,
`PerformanceDistributionAnalyzerTest` mock `LearningAnalyticsService`;
`LearningOutcomeAnalyticsServiceTest` mocks `GoalLearningPathService`;
`AttendanceAnalyticsServiceTest` mocks `AttendanceRecordRepository`;
`PredictiveEducationalAnalyticsServiceTest` mocks both analytics services). They share
`com.smart.tutor.insights.InsightsTestFixtures` rather than duplicating fixture-building code.

`AcademicAnalyticsControllerIT` boots the real Spring context against H2, seeds a real
`Student`/`Course`/`Classroom`/`Enrollment`, and mocks only `LearningAnalyticsService` and
`GoalLearningPathService` -- everything else (repositories, caching, export, the controller) runs
for real.
