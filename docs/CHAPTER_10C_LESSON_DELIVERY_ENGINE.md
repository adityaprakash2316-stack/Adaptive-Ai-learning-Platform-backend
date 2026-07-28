# Chapter 10C — Lesson Delivery Engine

**Status:** Implementation complete (Batch 1: package classes; Batch 2: controller, events, tests,
documentation — this document). Awaiting approval before Chapter 10D (Student Interaction Engine).

---

## 1. Why Lesson Delivery is separated from Conversation

The Conversation Engine (Chapter 10B) answers **"how do we say something to the student right
now?"** — greeting, instruction, follow-up question, and so on — as a function of *structural*
tutoring signals (step number, checkpoint flags, tutor status). It never carries actual
educational content; its templates render short, conversational turns.

The Lesson Delivery Engine answers a different question: **"what is the educational payload for
the step the student is now on?"** — the objective, explanation, worked examples, visual assets,
code snippets, and practice instructions that make up one step's actual teaching material.

Keeping these as two separate packages gives the architecture the same four properties Chapter
10B's own separation from the Adaptive Tutor Core established:

1. **Independent evolution.** Lesson content (templates, examples, difficulty wording) can change
   constantly without touching a single `conversation` class, and dialogue phrasing can change
   without touching a single `lesson` class.
2. **Single Responsibility at the package level.** `com.smart.tutor.conversation` owns *dialogue
   state*. `com.smart.tutor.lesson` owns *lesson delivery state* (`LessonState`, distinct from
   `ConversationState` and `TutorState`). Neither package needs the other's internals — both read
   only the same already-published `TutorSession`.
3. **Replaceability.** A future non-conversational consumer (e.g. a lesson-content export tool,
   or Chapter 10D's Student Interaction Engine) can call `LessonDeliveryService` directly without
   ever loading the `conversation` package, and vice versa.
4. **A mechanical (not just documented) safety boundary.** See §2.

## 2. Why Lesson Delivery consumes ExecutionPlan (via TutorSession)

The chapter brief names `TutorSession`, `ExecutionPlan`, `ExecutionStep`, and `ConversationContext`
as allowed inputs. This chapter's actual implementation reads only `TutorSession` directly —
exactly the same choice `ConversationContext` made relative to the same allowed-input list in
Chapter 10B:

- **`LessonContext.from(TutorSession, LessonState)`** is the *only* place this whole package reads
  a `TutorSession`. It copies out a small, fixed set of already-decided, structural fields
  (current step number/action/stage/objective, tutor status, checkpoint flags, total step count)
  and never retains a live reference back to the `TutorSession` itself.
- **`LessonStep`** is this chapter's own copy of `TutorContext.StepSnapshot` (Chapter 10A) —
  content-free (action, stage, description, objective, expected outcome, duration) — so nothing
  downstream ever needs to import `com.smart.tutor.execution.ExecutionStep` or `ExecutionPlan`
  directly. The `lesson` package sits exactly as far beneath the Adaptive Tutor Core as
  `TutorContext` itself sits beneath `ExecutionPlan`.
- **No import path exists** from `com.smart.tutor.lesson` to `com.smart.tutor.reasoning`,
  `.diagnosis`, `.strategy`, `.planning`, `.execution`, or `.conversation`. The only imports out of
  the package are `com.smart.tutor.adaptive.{TutorSession, TutorContext, TutorStatus}` — a
  type-level fact, not a convention, verified by inspection of every file in the package.

Because this boundary is structural, a future contributor extending `lesson` cannot accidentally
reach into an upstream engine without introducing a new, clearly visible dependency that code
review is built to catch.

## 3. Why lesson rendering is independent from reasoning

`LessonManager` and `LessonRenderer` are deliberately two different classes with two different
concerns, mirroring `DialogueManager` / `ConversationManager`'s own split in Chapter 10B:

- **`LessonManager`** decides **which lesson type applies** — one of the ten kinds in the brief's
  LESSON TYPES section — as a pure, deterministic function of `LessonStep.action()` (an
  `ExecutionAction` name carried as a plain string), checkpoint flags, terminal tutor status, and
  stage changes (via `LessonSequence`). It never inspects rendered content and never asks whether
  a step "went well."
- **`LessonRenderer`** decides **wording** — given that decision, what educational text a student
  reads. Rendering is placeholder substitution only (`{objective}`, `{description}`,
  `{expectedOutcome}` pulled from `LessonStep`) into pre-authored `LessonTemplate` rows. It never
  composes, scores, or generates new content — the same discipline `ConversationManager` follows
  for dialogue text.

This isolation means a wording change (editing a `LessonTemplate` row) can never accidentally
alter *which* lesson type is chosen, and a lesson-type-selection change (adjusting
`LessonManager`'s branching) can never accidentally alter *how* a given type is phrased. Per the
chapter brief's IMPORTANT section, neither class ever performs reasoning, generates diagnoses,
selects strategies, creates execution plans, evaluates student answers, updates memory, or
generates feedback — the entire package's job ends at handing back a `LessonContent` value.

## 4. Architecture diagram

```
                         TutorSession
                              |
                              v
                        ExecutionPlan
                    (via TutorContext /
                     TutorContext.StepSnapshot)
                              |
                              v
                 +-------------------------+
                 |  Lesson Delivery Engine  |   com.smart.tutor.lesson
                 |  (pure coordinator)      |
                 +-------------------------+
                    |                  |
                    v                  v
             LessonManager      LessonRenderer
          (decide LessonType)  (render LessonModule
                                 from LessonTemplate)
                    |                  |
                    +--------+---------+
                             v
                       LessonFactory
                     (assemble LessonContent)
                             |
                             v
                       LessonContent
                             |
                             v
                    Conversation Engine
                     (Chapter 10D consumer:
                    Student Interaction Engine)
                             |
                             v
                          Student
```

`LessonDeliveryService` wraps `LessonDeliveryEngine` with the same persistence/metrics shell
`ConversationService` wraps `ConversationEngine` with — live `LessonState` map, `LessonHistory`
row per delivery, `LessonMetrics` counters.

## 5. Sequence diagram — one `POST /api/v1/lesson/render` call

```
Client            LessonController      TutorSessionService   LessonDeliveryService  LessonDeliveryEngine  LessonManager  LessonRenderer  LessonHistoryService
  |  POST /render        |                       |                      |                    |                 |              |               |
  |---------------------->|                      |                      |                    |                 |              |               |
  |                       |--current(sessionId)->|                      |                    |                 |              |               |
  |                       |<---TutorSession-------|                     |                    |                 |              |               |
  |                       |--render(session)----------------------------->|                   |                 |              |               |
  |                       |                       |                      |--from(session)-----|  LessonContext  |              |               |
  |                       |                       |                      |--deliver(context)->|                 |              |               |
  |                       |                       |                      |                    |--decide(ctx)--->|              |               |
  |                       |                       |                      |                    |<--LessonDecision-|              |               |
  |                       |                       |                      |                    |--render(ctx,decision)---------->|               |
  |                       |                       |                      |                    |<--LessonContent-----------------|               |
  |                       |                       |                      |<--Outcome(state, content)------------|                 |               |
  |                       |                       |                      |--record(id, content, state)---------------------------------------->|
  |                       |                       |                      |--recordLessonDelivered() [LessonMetrics]                              |
  |                       |<--LessonContent-------|                      |                    |                 |              |               |
  |                       |--toDto(content)------>| LessonMapper         |                    |                 |              |               |
  |<---200 LessonDTO------|                       |                      |                    |                 |              |               |
```

## 6. Package diagram

```
com.smart.tutor.lesson                  com.smart.tutor.lesson.dto
├── LessonStep                          └── LessonDTO
├── LessonSequence
├── LessonState                         com.smart.tutor.model  (deviation, see §7)
├── LessonContext                       ├── LessonTemplate
├── LessonExplanation                   ├── LessonHistory
├── LessonExample                       └── LessonAudit
├── LessonVisualization
├── LessonModule                        com.smart.tutor.repository  (deviation, see §7)
├── LessonContent (+ LessonType enum)   ├── LessonTemplateRepository
├── LessonManager                       ├── LessonHistoryRepository
├── LessonRenderer                      └── LessonAuditRepository
├── LessonFactory
├── LessonDeliveryEngine                com.smart.tutor.controller
├── LessonDeliveryService                └── LessonController
├── LessonMapper
├── LessonHistoryService                com.smart.tutor.event
├── LessonMetrics                       ├── LessonStartedEvent
└── LessonMetricsService                ├── LessonRenderedEvent
                                         ├── LessonCompletedEvent
                                         ├── LessonStoredEvent
                                         ├── LessonAuditedEvent
                                         └── LessonEventPublisher
```

## 7. Deliberate deviations from the brief's flat CREATE PACKAGE layout

`LessonTemplate`, `LessonHistory`, and `LessonAudit` are JPA entities placed in
`com.smart.tutor.model` (with their repositories in `com.smart.tutor.repository`) rather than the
flat `lesson/` layout the brief's CREATE PACKAGE section lists — the same deliberate, documented
deviation Chapters 10A and 10B made for their own history/audit/template entities, so every JPA
entity in the codebase lives in one consistent place. `LessonTemplateRepository` ships as
supporting infrastructure alongside `LessonTemplate`, the same way `ConversationTemplateRepository`
shipped alongside `ConversationTemplate` in Chapter 10B without being named directly in that
chapter's own CREATE PACKAGE list.

## 8. Lesson flow diagram — `LessonType` decision per `ExecutionAction`

```
TutorStatus terminal?  ────────────────────────────────► SESSION_COMPLETION
        │ no
        ▼
checkpoint or blockingCheckpoint? ─────────────────────► ASSESSMENT_PREPARATION
        │ no
        ▼
stage changed since last delivery (and not first step)? ► LESSON_TRANSITION
        │ no
        ▼
map ExecutionAction ─► INTRODUCTION            ─► CONCEPT_INTRODUCTION
                     ─► CONCEPT_EXPLANATION     ─► THEORY_EXPLANATION
                     ─► TEACHING_METHOD         ─► CODE_WALKTHROUGH
                     ─► EXAMPLE                 ─► WORKED_EXAMPLE
                     ─► PRACTICE                ─► PRACTICE_INSTRUCTION
                     ─► DIFFICULTY_PROGRESSION  ─► VISUAL_ILLUSTRATION
                     ─► KNOWLEDGE_CHECK / MINI_ASSESSMENT / CONFIDENCE_CHECK
                                                 ─► ASSESSMENT_PREPARATION
                     ─► REVISION                ─► REVISION_SUMMARY
                     ─► FEEDBACK_CHECKPOINT      ─► LESSON_TRANSITION
                     ─► SESSION_COMPLETION       ─► SESSION_COMPLETION
```

**Design assumption flagged for verification:** because this chapter never reads Learning
Diagnosis or Strategy Selection output (per the brief's INPUT section), the `ExecutionAction` →
`LessonType` mapping is necessarily structural rather than pedagogical. `TEACHING_METHOD` maps to
`CODE_WALKTHROUGH` and `DIFFICULTY_PROGRESSION` maps to `VISUAL_ILLUSTRATION` as deterministic
defaults chosen to give every one of the ten `LessonType` constants a reachable path — not because
every teaching-method step is code or every difficulty-progression step is visual. This mapping
lives in exactly one place (`LessonManager#actionToLessonType`) and is fully unit-tested; it can be
revisited without touching any other class if a future chapter introduces a richer signal.

## 9. How Chapter 10D (Student Interaction Engine) will consume LessonContent

Chapter 10D is expected to sit directly downstream of this chapter, the same way the Conversation
Engine sits downstream of the Adaptive Tutor Core:

- **Read-only consumption.** Chapter 10D will call `LessonDeliveryService#render` /
  `LessonDeliveryService#next` (or the `LessonController` endpoints) to obtain a `LessonContent`
  for the student's current step, exactly as `ConversationService` reads a `TutorSession` without
  ever mutating the Adaptive Tutor Core's own state.
- **No new import path into `lesson`.** Chapter 10D should depend on `LessonContent`,
  `LessonDTO`, and `LessonDeliveryService`'s public methods only — never on `LessonManager`,
  `LessonRenderer`, or any other internal collaborator, mirroring how `ConversationController`
  depends on `ConversationService`'s public surface only.
- **Student responses stay out of this package.** `LessonContent` carries no field for a student's
  answer or interaction outcome — that belongs entirely to Chapter 10D's own domain, the same way
  student replies are threaded through `ConversationContext.withStudentMessage`, not through this
  chapter's `LessonContext`.
- **Events are the async integration point.** `LessonEventPublisher` (this batch) is ready to be
  wired into `LessonDeliveryService` as a reviewed follow-up change; Chapter 10D can subscribe to
  `LessonRenderedEvent` / `LessonCompletedEvent` rather than polling, once that wiring lands.

---

*Both batches of Chapter 10C are now complete. Awaiting approval before beginning Chapter 10D
(Student Interaction Engine).*
