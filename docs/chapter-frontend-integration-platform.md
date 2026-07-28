# Enterprise Frontend Integration Platform

## Why this layer exists

Before this chapter, the React frontend's only path to the backend was the
same controllers every other consumer uses -- controllers that return JPA
entities in places, that were never designed around pagination/sorting/
filtering, and that don't share one response envelope. This chapter adds
`com.smart.tutor.frontend`, a dedicated integration layer that sits in front
of the existing services and re-shapes their output into frontend-ready
DTOs and view models, with one consistent request/response contract.

**Nothing in this package contains business logic.** Every controller here
aggregates already-completed services (`AnalyticsService`,
`PersonalizationService`, `EducationalIntelligenceService`,
`LessonHistoryRepository`, `TutorHistoryRepository`, `StudentRepository`,
etc.) and translates their output. Where a computation looks like it could
be "logic" (e.g. deciding which notifications to surface), it is a
presentation-layer threshold check against a band/severity the relevant
engine already computed -- never a new decision.

## Honest scoping: what "Teacher" and "Admin" mean here

The backend has no authentication system and no `Teacher`/`Admin` entity or
identity model. Rather than invent one (which the brief explicitly
prohibits -- "Do NOT... Authentication Rewrite", "Do NOT Business Logic"),
this chapter is honest about what already exists:

- **Teacher** maps onto `AnalyticsService.buildTeacherDashboard()`, which is
  a **system-wide aggregate across all students**, not a per-teacher view.
  `TeacherFrontendController` exposes it as-is.
- **Admin** has no backing service at all. `AdminFrontendController` exposes
  a `SystemOverviewDTO` built purely from read-only repository counts
  (`StudentRepository.count()`, `TutoringSessionRepository.count()`, etc.)
  -- genuine aggregation, not a fabricated admin domain.
- **Course** has no backing entity (the closest concept is `Concept`, a
  topic/skill unit) and is intentionally not exposed as a distinct frontend
  DTO in this pass, to avoid mapping a real entity onto a name that would
  mislead the frontend about what it represents.
- **Settings** is a read view of the student's already-computed
  `PersonalizationProfile` (Chapter 11B) -- not a new preferences model.
- **Notifications** are derived by simple threshold checks against
  already-computed bands (knowledge-gap severity, learning readiness) --
  not a new notification system.

## Package layout

```
com.smart.tutor.frontend
├── common/        ApiResponse<T>, PagedResponse<T>, ErrorResponse, ValidationResponse, SuccessResponse
├── pagination/     PageRequestDTO, PageMetadata
├── sorting/        SortRequestDTO, SortDirection
├── filters/        FilterCriteria
├── search/         SearchRequestDTO (query + page + sort + filters, cursor field reserved)
├── requests/       SearchStudentsRequest (validated, wire-facing)
├── projection/     StudentSummaryProjection (Spring Data interface projection)
├── repository/     FrontendStudentRepository (additive, read-only, alongside StudentRepository)
├── dto/
│   ├── student/    StudentProfileDTO, StudentProgressDTO, StudentSettingsDTO
│   ├── teacher/    TeacherOverviewDTO, AtRiskStudentDTO
│   ├── admin/      SystemOverviewDTO
│   ├── dashboard/  AnalyticsSummaryDTO, RecommendationSummaryDTO, LearningPathSummaryDTO,
│   │               KnowledgeGapSummaryDTO, ReflectionSummaryDTO, NotificationDTO
│   └── workspace/  RecentActivityItemDTO
├── viewmodel/      DashboardViewModel, WorkspaceViewModel, SidebarViewModel, HeaderViewModel,
│                   ProfileViewModel, QuickActionsViewModel, RecentActivityViewModel,
│                   LearningSummaryViewModel, StatisticsSummaryViewModel, OverviewCardsViewModel
├── mapper/         StudentFrontendMapper, RecentActivityFrontendMapper (entity -> DTO)
├── assembler/      StudentDashboardAssembler, WorkspaceAssembler, TeacherOverviewAssembler,
│                   AdminOverviewAssembler, ProfileAssembler (DTO -> view model composition)
├── responses/      FrontendResponseFactory (response-envelope builders)
├── exception/      FrontendGlobalExceptionHandler (scoped to this package only)
└── controller/     StudentFrontendController, TeacherFrontendController,
                     AdminFrontendController, DashboardFrontendController,
                     WorkspaceFrontendController
```

`mapper/` translates a single entity/record into a DTO with no
composition. `assembler/` composes multiple already-mapped DTOs (plus
data pulled straight from existing services) into a view model. Keeping
those two responsibilities in separate packages is what lets each be
tested independently, and matches the "DTO Assemblers / Mapper Utilities"
distinction in the brief.

## The dashboard is Phase 5's biggest customer

`DashboardFrontendController` calls `EducationalIntelligenceService.preview
(studentId)` -- the Phase 5 engine -- and that single call already supplies
the analytics, personalization, knowledge-gap, recommendation, difficulty,
learning-path, and reflection summaries the brief asks for. This chapter
does not re-orchestrate those seven engines itself; `StudentDashboardAssembler`
just reshapes `EducationalIntelligenceProfile` plus the legacy
`AnalyticsService.buildStudentDashboard()` response into `DashboardViewModel`.
This is the payoff of building Phase 5 first: the integration layer for the
frontend was mostly already done by the integration layer for ML.

## Read-only by design

Every frontend controller method is wrapped in `@Transactional(readOnly =
true)`. `WorkspaceFrontendController` in particular only reads
`LessonHistoryRepository`/`TutorHistoryRepository` -- it never calls
`LessonDeliveryService.render`/`.next` or `TutorSessionService`'s
session-mutating methods, so loading a workspace view can never itself
create new history rows.

## Standard response envelopes

| Type | Used for |
| --- | --- |
| `ApiResponse<T>` | Single-object endpoints (`success`, `data`, `message`, `timestamp`) |
| `PagedResponse<T>` | List endpoints (`data` + `PageMetadata`) |
| `ErrorResponse` | Any thrown `ResponseStatusException` (e.g. 404 student not found) |
| `ValidationResponse` | `MethodArgumentNotValidException` / `ConstraintViolationException`, with per-field messages |
| `SuccessResponse` | Reserved for future action-style endpoints with no data payload |

All four failure/success types are produced through
`FrontendGlobalExceptionHandler`, a `@RestControllerAdvice` scoped to
`com.smart.tutor.frontend.controller` only -- it does not change the error
behavior of any pre-existing controller elsewhere in the backend.

## Pagination, sorting, filtering, search

`GET /api/frontend/student/search` is the one endpoint in this chapter that
exercises the full pagination/sorting/filtering/search stack:

- `SearchStudentsRequest` is the validated, wire-facing request (bean
  validation on `page`, `size`, `sortDirection`).
- The controller builds a Spring Data `Pageable` from it and calls
  `FrontendStudentRepository.search(query, learningStyle, pageable)`.
- `FrontendStudentRepository` returns `Page<StudentSummaryProjection>` --
  an interface-based Spring Data projection, so the query selects only
  `id`/`name`/`email`/`learningStyle` columns instead of hydrating full
  `Student` entities (the "DTO Projection" / batch-fetching performance
  requirement).
- `SearchRequestDTO`/`FilterCriteria` (in `search/`/`filters/`) are the
  general-purpose versions of the same shape, ready for the next list
  endpoint that needs them, and `SearchRequestDTO.cursor` is reserved so the
  wire contract will not need to change again if/when this moves to
  cursor-based pagination.

## Caching

The teacher endpoints call `AnalyticsService.buildTeacherDashboard()`,
which invokes an LLM-backed narrative agent -- expensive to recompute on
every poll. Both `TeacherFrontendController` endpoints are `@Cacheable`.
This required one small, behavior-preserving change to Phase 5's
`EducationalIntelligenceConfig`: its `ConcurrentMapCacheManager` was
constructed with a fixed cache-name list (`educationalIntelligenceProfiles`
only), which would make any other module's `@Cacheable` cache name fail at
call time, since Spring resolves a single unqualified `CacheManager` bean
by default. Switching to the no-arg (dynamic) constructor keeps this the
one shared `CacheManager` for the whole application -- with no behavior
change for the existing Phase 5 cache -- while letting this chapter (and
any future module) register its own cache names without a bean-ambiguity
conflict.

## API summary

| Method | Path | Returns |
| --- | --- | --- |
| `GET` | `/api/frontend/student/{studentId}/profile` | `ApiResponse<ProfileViewModel>` |
| `GET` | `/api/frontend/student/{studentId}/progress` | `ApiResponse<StudentProgressDTO>` |
| `GET` | `/api/frontend/student/search` | `PagedResponse<StudentProfileDTO>` |
| `GET` | `/api/frontend/teacher/overview` | `ApiResponse<TeacherOverviewDTO>` (cached) |
| `GET` | `/api/frontend/teacher/at-risk-students` | `ApiResponse<List<AtRiskStudentDTO>>` (cached) |
| `GET` | `/api/frontend/admin/overview` | `ApiResponse<SystemOverviewDTO>` |
| `GET` | `/api/frontend/dashboard/{studentId}` | `ApiResponse<DashboardViewModel>` |
| `GET` | `/api/frontend/workspace/{studentId}` | `ApiResponse<WorkspaceViewModel>` |

## OpenAPI / Swagger

The project does not currently depend on `springdoc-openapi`. Rather than
introduce annotation imports that might not resolve, this chapter prepares
for documentation instead of guessing at it: every DTO, view model, and
controller method carries descriptive Javadoc, and endpoint shapes are
listed above. Adding `springdoc-openapi-starter-webmvc-ui` (and the
corresponding `@Operation`/`@Schema` annotations) is a natural next step but
is a new dependency and therefore out of scope for "only extend the
project" without an explicit go-ahead.

## What was deliberately not built

- No new AI/ML logic, prediction, or inference of any kind.
- No changes to authentication (none exists) or to the database schema
  beyond the one behavior-preserving cache-manager tweak described above.
- No frontend pages -- this chapter is API-only.
- No duplicate business logic -- every number in every DTO traces back to
  an existing service or repository call.

This completes Chapter 1 of the Enterprise Frontend Integration Platform.
Stopping here for review and approval before Chapter 2.
