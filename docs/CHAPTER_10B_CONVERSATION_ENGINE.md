# Chapter 10B — Conversation Engine

**Status:** Implementation complete (Batch 1: package classes; Batch 2: controller, events, tests,
documentation — this document). Awaiting approval before Chapter 10C (Lesson Delivery Engine).

---

## 1. Why the Conversation Engine is separate from the Adaptive Tutor Core

The Adaptive Tutor Core (Chapter 10A) answers one question: **"what should happen next in this
tutoring session?"** — it advances a `TutorSession` through an `ExecutionPlan`, one `ExecutionStep`
at a time, and reports *what* step the session is now on.

The Conversation Engine answers a different question: **"how do we say that to the student?"** —
given the step the Adaptive Tutor Core is already on, it decides the *shape* of the next message
(a greeting, an instruction, a follow-up question, ...) and renders the actual text.

Keeping these as two separate packages, communicating through one narrow read of `TutorSession`,
gives the architecture four concrete properties:

1. **Independent evolution.** Wording, tone, and dialogue pacing can change constantly (new
   templates, new phrasing rules, A/B-tested prompts) without ever touching `AdaptiveTutorEngine`,
   `TutorLifecycleManager`, or any other completed 10A class. Conversely, tutoring logic
   (checkpoints, step sequencing, session lifecycle) can evolve without touching a single
   `conversation` class.
2. **Single Responsibility at the package level, not just the class level.** `com.smart.tutor.
   adaptive` owns *tutoring state*. `com.smart.tutor.conversation` owns *dialogue state*
   (`ConversationState`, distinct from `TutorState`). Neither package needs to know the other's
   internals, only its public, already-published shape (`TutorSession`).
3. **Replaceability.** A future channel — voice, a different chat UI, a batch "generate all
   messages for review" tool — can sit in front of `ConversationEngine` without requiring any
   change to how tutoring itself is decided. Equally, a future non-conversational front end
   (e.g. a pure dashboard) can use the Adaptive Tutor Core directly and never load the
   `conversation` package at all.
4. **A mechanical (not just documented) safety boundary.** See §2.

## 2. Why the Conversation Engine never performs educational reasoning

The chapter brief is explicit: this package must never evaluate a student's answer, update memory,
select a teaching strategy, or perform diagnosis or reasoning. That boundary is enforced
structurally, not just by convention:

- **`ConversationContext.from(TutorSession, ConversationState)`** is the *only* place this whole
  package reads a `TutorSession`, and it copies out a small, fixed set of already-decided,
  structural fields (current step number/stage/objective, tutor status, checkpoint flags). It
  never retains a live reference to the `TutorSession`, so nothing downstream — `DialogueManager`,
  `ConversationManager`, `ConversationFactory` — can reach back into the Adaptive Tutor Core, let
  alone into the Prediction Engine, Reasoning Engine, Learning Diagnosis, Strategy Selection,
  Execution Planning, Memory, or Knowledge Graph. Those upstream engines are simply not on this
  package's classpath dependency graph in any importable way.
- **`DialogueManager`** — the one class that decides *what kind* of message comes next — branches
  only on structural signals (turn count, tutor status, checkpoint booleans, step number, stage
  name, "is a reply present"). It never asks "was that answer correct" or "what should the student
  learn next"; those questions belong to Learning Diagnosis and Strategy Selection, which this
  package never calls.
- **`ConversationManager`** only ever does placeholder substitution into pre-authored template
  text (`{objective}`, `{description}`, `{studentMessage}`). It never composes, summarizes,
  scores, or generates new educational content.

Because the "never reach past `ConversationContext`" rule is a *type-level* fact (there is no
import path from `com.smart.tutor.conversation` to `com.smart.tutor.reasoning`, `.diagnosis`,
`.strategy`, `.planning`, memory, or the knowledge graph), a future contributor extending this
package cannot accidentally violate the brief's boundary without introducing a new, clearly
visible dependency — the kind of change code review is built to catch.

## 3. Why dialogue is isolated from tutoring decisions

`DialogueManager` and `ConversationManager` are deliberately two different classes with two
different concerns, mirroring `ConversationEngine`'s own split of "decide" vs "render":

- `DialogueManager` decides **flow** — which of the eleven supported conversation kinds applies
  right now, and what `ConversationState` results.
- `ConversationManager` decides **wording** — given that decision, what text a human reads.

This isolation means a wording change (editing a `ConversationTemplate` row, or changing the
default fallback text in `ConversationManager#defaultTemplateFor`) can never accidentally alter
*when* a follow-up question is asked versus an instruction is given, and a flow change (adjusting
`DialogueManager`'s branching) can never accidentally alter *how* a given message type is phrased.
Each responsibility has exactly one class that owns it, per the chapter brief's Single
Responsibility Principle requirement.

---

## 4. Architecture Diagram

```mermaid
graph TD
    subgraph "Chapter 10A — Adaptive Tutor Core (not modified)"
        TS[TutorSession]
    end

    subgraph "Chapter 10B — Conversation Engine"
        CC[ConversationContext]
        CE[ConversationEngine]
        DM[DialogueManager]
        CM[ConversationManager]
        CF[ConversationFactory]
        CR[ConversationResponse]
        CServ[ConversationService]
        CHS[ConversationHistoryService]
        CMet[ConversationMetrics]
        CMS[ConversationMetricsService]
        CMap[ConversationMapper]
        CDTO[ConversationDTO]
        CCtl[ConversationController]
        CTR[ConversationTemplateRepository]
        CHR[ConversationHistoryRepository]
        CAR[ConversationAuditRepository]
        EvPub[ConversationEventPublisher]
    end

    subgraph Student
        Stu((Student))
    end

    TS -->|"read-only, per turn"| CC
    CC --> CE
    CE --> DM
    DM -->|"DialogueDecision"| CE
    CE --> CM
    CM -->|"reads templates"| CTR
    CM --> CF
    CF --> CR
    CE -->|"Outcome(state, response)"| CServ
    CServ -->|"persist row"| CHS
    CHS --> CHR
    CServ --> CMet
    CMet --> CMS
    CHS --> CMS
    CServ --> CCtl
    CCtl --> CMap
    CMap --> CDTO
    CDTO -->|"HTTP JSON"| Stu
    CServ -.->|"forward dependency, not yet wired"| EvPub
    EvPub -.-> CAR

    style TS fill:#e8e8e8,stroke:#888
    style EvPub stroke-dasharray: 5 5
    style CAR stroke-dasharray: 5 5
```

## 5. Sequence Diagram — one conversation turn (`POST /api/v1/conversation/reply`)

```mermaid
sequenceDiagram
    participant Student
    participant Ctl as ConversationController
    participant TSS as TutorSessionService (10A)
    participant Serv as ConversationService
    participant Eng as ConversationEngine
    participant DM as DialogueManager
    participant Mgr as ConversationManager
    participant Tpl as ConversationTemplateRepository
    participant Fac as ConversationFactory
    participant Hist as ConversationHistoryService
    participant Met as ConversationMetrics
    participant Map as ConversationMapper

    Student->>Ctl: POST /reply {tutorSessionId, studentMessage}
    Ctl->>TSS: current(tutorSessionId)
    TSS-->>Ctl: TutorSession
    Ctl->>Serv: reply(session, ConversationRequest)
    Serv->>Serv: look up / seed ConversationState
    Serv->>Eng: coordinate(ConversationContext)
    Eng->>DM: decide(context)
    DM-->>Eng: DialogueDecision (type, action, nextState)
    Eng->>Mgr: create(context, decision)
    Mgr->>Tpl: findFirstByMessageTypeAndActiveTrueOrderByIdAsc(type)
    Tpl-->>Mgr: ConversationTemplate (or empty)
    Mgr->>Fac: build(context, type, message, action, nextState)
    Fac-->>Mgr: ConversationResponse
    Mgr-->>Eng: ConversationResponse
    Eng-->>Serv: Outcome(nextState, response)
    Serv->>Hist: record(tutorSessionId, response, nextState)
    Serv->>Met: recordMessageGenerated() [+ started/completed as applicable]
    Serv-->>Ctl: ConversationResponse
    Ctl->>Map: toDto(response)
    Map-->>Ctl: ConversationDTO
    Ctl-->>Student: 200 OK (ConversationDTO JSON)
```

## 6. Package Diagram

```mermaid
graph LR
    subgraph com.smart.tutor.conversation
        direction TB
        A1[ConversationEngine]
        A2[ConversationService]
        A3[ConversationManager]
        A4[DialogueManager]
        A5[ConversationContext]
        A6[ConversationState]
        A7[ConversationResponse]
        A8[ConversationRequest]
        A9[ConversationHistoryService]
        A10[ConversationMetrics]
        A11[ConversationMetricsService]
        A12[ConversationStatistics]
        A13[ConversationFactory]
        A14[ConversationMapper]
        A15["conversation.dto.*"]
    end

    subgraph com.smart.tutor.model
        B1[ConversationHistory]
        B2[ConversationAudit]
        B3[ConversationTemplate]
    end

    subgraph com.smart.tutor.repository
        C1[ConversationHistoryRepository]
        C2[ConversationAuditRepository]
        C3[ConversationTemplateRepository]
    end

    subgraph com.smart.tutor.controller
        D1[ConversationController]
    end

    subgraph com.smart.tutor.event
        E1["Conversation*Event (5)"]
        E2[ConversationEventPublisher]
    end

    subgraph com.smart.tutor.adaptive [com.smart.tutor.adaptive — Chapter 10A]
        F1[TutorSession]
        F2[TutorSessionService]
    end

    D1 --> A2
    D1 --> A14
    D1 --> F2
    A2 --> A1
    A2 --> A9
    A2 --> A10
    A9 --> C1
    C1 --> B1
    A3 --> C3
    C3 --> B3
    C2 --> B2
    A5 --> F1
    E2 -.-> E1
```

## 7. Conversation Flow Diagram — `DialogueManager` decision order

```mermaid
flowchart TD
    Start([decide]) --> Q1{turnCount == 0?}
    Q1 -->|yes| Greeting[GREETING]
    Q1 -->|no| Q2{TutorStatus == PAUSED?}
    Q2 -->|yes| Transition1[TRANSITION]
    Q2 -->|no| Q3{TutorStatus terminal?}
    Q3 -->|yes, not yet closed| Completion[COMPLETION_MESSAGE]
    Q3 -->|yes, already closed| Closing[SESSION_CLOSING]
    Q3 -->|no| Q4{student reply present?}
    Q4 -->|yes| Alt[ENCOURAGEMENT / CLARIFICATION]
    Q4 -->|no| Q5{blocking checkpoint?}
    Q5 -->|yes| Practice[PRACTICE_PROMPT]
    Q5 -->|no| Q6{checkpoint?}
    Q6 -->|yes| FollowUp[FOLLOW_UP_QUESTION]
    Q6 -->|no| Q7{stepNumber == 1?}
    Q7 -->|yes| Concept[CONCEPT_INTRODUCTION]
    Q7 -->|no| Q8{stage contains REVIS?}
    Q8 -->|yes| Revision[REVISION_PROMPT]
    Q8 -->|no| Q9{step changed since last turn?}
    Q9 -->|yes| Transition2[TRANSITION]
    Q9 -->|no| Instruction[INSTRUCTION]
```

---

## 8. How Chapter 10C (Lesson Delivery Engine) will use `ConversationResponse`

`ConversationResponse` is this chapter's one and only output (per the brief's IMPORTANT section),
and it is designed to be a clean *input* for whatever sits downstream of it:

- **`currentTutorStep`** and **`conversationState`** tell Chapter 10C exactly which step the
  Adaptive Tutor Core is on and how far the dialogue around it has progressed, without Chapter 10C
  needing to re-derive either from a raw `TutorSession`.
- **`messageType`** (one of the eleven `ConversationMessageType` values) is the signal a Lesson
  Delivery Engine is expected to key off of: for example, treating a `CONCEPT_INTRODUCTION` or
  `INSTRUCTION` message as the trigger to attach or render actual lesson content (slides, media,
  worked examples) alongside the conversational text this chapter already produced, and treating
  a `PRACTICE_PROMPT` or `FOLLOW_UP_QUESTION` as the trigger to attach an interactive exercise.
- **`expectedStudentAction`** gives Chapter 10C a human-readable statement of what the UI should
  prompt the student to do next, without Chapter 10C needing to inspect `DialogueManager`'s
  internal decision logic at all.
- **`message`** is the conversational text a Lesson Delivery Engine is expected to display
  *alongside*, not instead of, whatever lesson content it generates — this chapter never produces
  lesson content itself, only the surrounding dialogue.

In short: Chapter 10C is expected to *consume* `ConversationResponse` values (most naturally by
having `ConversationService#send`/`#reply` called first, then reading the returned
`ConversationResponse` to decide what lesson material to attach) rather than to call into
`DialogueManager` or `ConversationManager` directly — the same one-directional dependency shape
this chapter itself uses against the Adaptive Tutor Core.

---

## 9. Batch 2 contents (this delivery)

| Category | Files |
|---|---|
| Controller | `controller/ConversationController.java`, `conversation/dto/ConversationSendRequest.java`, `conversation/dto/ConversationReplyRequest.java` |
| Events | `event/ConversationStartedEvent.java`, `ConversationMessageGeneratedEvent.java`, `ConversationPausedEvent.java`, `ConversationResumedEvent.java`, `ConversationCompletedEvent.java`, plus `event/ConversationEventPublisher.java` (forward-wiring facade, mirroring `TutorEventPublisher` from Chapter 10A) |
| Tests | `ConversationEngineTest`, `DialogueManagerTest`, `ConversationServiceTest`, `ConversationHistoryServiceTest`, `ConversationAuditRepositoryTest`, `ConversationMetricsTest`, `ConversationMetricsServiceTest`, `ConversationControllerTest`, `ConversationControllerIT` |
| Documentation | This file |

**Not modified:** every file delivered in Batch 1 (`ConversationEngine`, `ConversationService`,
`ConversationManager`, `DialogueManager`, `ConversationContext`, `ConversationState`,
`ConversationResponse`, `ConversationRequest`, `ConversationHistory`/`ConversationHistoryRepository`/
`ConversationHistoryService`, `ConversationAudit`/`ConversationAuditRepository`,
`ConversationMetrics`/`ConversationMetricsService`, `ConversationStatistics`,
`ConversationFactory`, `ConversationMapper`, `ConversationDTO`, `ConversationTemplate`/
`ConversationTemplateRepository`), nor anything in `com.smart.tutor.adaptive` (Chapter 10A) or any
earlier chapter (9A–9F).

**Known forward dependency (unchanged from Batch 1):** `ConversationAuditService` — the service
that would write `ConversationAudit` rows on conversation completion — is still not part of this
batch. `ConversationEventPublisher` is therefore not yet called from `ConversationService`, the
same documented gap `TutorEventPublisher` has relative to `AdaptiveTutorService` in Chapter 10A.

---

**Awaiting approval before proceeding to Chapter 10C (Lesson Delivery Engine).**
