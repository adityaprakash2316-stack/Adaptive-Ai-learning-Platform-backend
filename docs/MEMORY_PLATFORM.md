# Memory Platform (Phase 9D)

## What this is

A durable, cross-session record of significant learning facts about a
student -- what's been taught, weak/strong areas, mistakes, achievements,
observed preferences -- so "continue where we left off" is answerable
without replaying every past conversation.

**Not a duplicate of `ConversationHistory`.** `ConversationHistory`
(Chapter 10B) is a per-turn dialogue transcript tied to one conversation.
This is a coarser, append-only stream of *facts worth remembering*
across every session a student ever has -- a different retention
horizon and a different question ("what do we know about this student"
vs. "what did they say in this exchange").

## Model

`StudentMemoryEntry`: `studentId`, optional `sessionId`/`conceptId`,
an `eventType` (`TOPIC_TAUGHT`, `WEAK_AREA_IDENTIFIED`,
`STRONG_AREA_IDENTIFIED`, `MISTAKE_MADE`, `ACHIEVEMENT`,
`PREFERENCE_OBSERVED`, `PLAN_GENERATED`), a short `summary`, an
`importance` score, a `status` (`ACTIVE` / `ARCHIVED` / `CONSOLIDATED`),
an optional `consolidatedIntoId`, and a timestamp. `V4__memory_platform.sql`
adds the table; `V5__memory_intelligence.sql` adds `importance`, `status`,
and `consolidatedIntoId` on top of it. No row is ever deleted or rewritten
by anything in this platform -- consolidation and forgetting both work by
changing `status`, never by removing data.

## Endpoints

| Method | Path | Notes |
|--------|------|-------|
| POST | `/api/v1/memory` | Record one fact |
| GET | `/api/v1/memory/{studentId}?page=&size=` | Paginated raw history, newest first, ACTIVE only |
| GET | `/api/v1/memory/{studentId}/resume` | Collapsed "resume context": last topic taught, recent weak/strong areas, recent achievements, last activity time. 404 only if this student has no memory entries at all, ever |
| GET | `/api/v1/memory/{studentId}/search?conceptId=&keyword=&page=&size=` | Topic search, keyword search, both, or neither |
| GET | `/api/v1/memory/{studentId}/analytics` | Growth, retention, and utilization stats |
| POST | `/api/v1/memory/{studentId}/consolidate` | Runs one consolidation pass |
| POST | `/api/v1/memory/{studentId}/forget` | Runs one forgetting pass |

## Integration

`TutorPlanService` (see `docs/TUTOR_PLAN_ORCHESTRATION.md`) records a
`PLAN_GENERATED` entry after every successful run. `TutoringService`
also writes:

| Event | Where |
|-------|-------|
| `TOPIC_TAUGHT` | `startSession`, once per new session |
| `MISTAKE_MADE` | any turn where the agent's response includes a non-blank `misconception` |
| `ACHIEVEMENT` | verification ends `MASTERED` |
| `STRONG_AREA_IDENTIFIED` | verification ends `MASTERED` with zero hints and on the first attempt |
| `WEAK_AREA_IDENTIFIED` | verification ends `SURFACE_ONLY` or `STILL_CONFUSED` |

`PREFERENCE_OBSERVED` is still unwired -- nothing in the current
turn-handling flow produces an explicit preference signal to record.

## Importance scoring

`MemoryImportanceScorer` assigns a base weight per `MemoryEventType` at
creation time (`ACHIEVEMENT` 0.90 down to `TOPIC_TAUGHT` 0.30 -- see the
class for the full table), then applies an exponential recency decay at
read time (60-day half-life) to get an entry's *effective* importance.
Base weight is stored; decay is always computed live against "now," never
baked into the stored value. This is the ranking signal both
`MemoryConsolidationService` and `MemoryForgettingService` use.

Deliberately excludes "conversation frequency" and "teacher feedback"
from the original brief's factor list -- there's no real data source for
either in this codebase yet, and faking a constant for them would be
misleading rather than useful.

## Consolidation

`MemoryConsolidationService` groups a student's ACTIVE entries by
`(conceptId, eventType)`. Any group with more than one entry gets a
single survivor kept ACTIVE (the entry with the highest effective
importance), and every other entry in the group is marked `CONSOLIDATED`
with `consolidatedIntoId` pointing at the survivor. No summary text is
generated and no row is deleted -- consolidated entries remain queryable
for audit/analytics, they just drop out of `recentHistory`/`resumeContext`/
`search`. Triggered on demand via `POST /api/v1/memory/{studentId}/consolidate`;
publishes one `MemoryConsolidatedEvent` per pass if anything changed.

## Forgetting

`MemoryForgettingService` archives ACTIVE entries that are both older
than `memory.forgetting.min-age-days` (default 90) and whose effective
importance is below `memory.forgetting.importance-threshold` (default
0.15) -- both conditions required, so a brand-new low-importance entry or
an old high-importance one is left alone either way. Archived entries are
marked `ARCHIVED`, not deleted. Triggered on demand via
`POST /api/v1/memory/{studentId}/forget`; publishes one `MemoryArchivedEvent`
per pass if anything was archived. Kept on-demand rather than a scheduled
job deliberately -- running this automatically on a timer is an
operational decision (load, cadence, monitoring) for whoever deploys this,
not something to bake in silently. Wiring it into the scheduler
infrastructure `workflow/configuration/WorkflowAutoConfiguration` already
provides is a small follow-up once that's decided.

## Analytics

`GET /api/v1/memory/{studentId}/analytics` returns: total/active/archived/
consolidated entry counts (retention), entries created in the last 7 and
30 days (growth), an active-entry breakdown by event type plus the
average effective importance of the active set (utilization), and the
student's oldest/newest entry timestamps.

## Events

`MemoryCreatedEvent` fires on every `record()` call. `MemoryConsolidatedEvent`
and `MemoryArchivedEvent` fire once per pass (not per entry) from the two
services above. Published via `MemoryEventPublisher`, the same
dedicated-publisher-per-domain pattern every other chapter already uses
(e.g. `LearningDiagnosisEventPublisher`).

## Search

`GET /api/v1/memory/{studentId}/search?conceptId=&keyword=&page=&size=`
-- optional `conceptId` ("topic search") and/or `keyword` (case-insensitive
substring match against `summary`) filters, either, both, or neither
(falls back to plain recent ACTIVE history). A single optional-filter
query (`StudentMemoryRepository#search`), not an embedding/vector search.

## What is still left out

- No embedding/semantic-search over memory entries -- search above is
  still type/keyword filtering, not "find the memory most relevant to
  this new question." A real semantic search needs an embedding store
  and similarity index -- a much larger, separately-reviewable addition.
- No teacher-facing memory annotation feature, so "teacher feedback" is
  not a scoring input (see Importance scoring above).
- Forgetting/consolidation are on-demand, not scheduled -- see Forgetting
  above for why.
