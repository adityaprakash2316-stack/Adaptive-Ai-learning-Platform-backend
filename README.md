# AI Tutor Backend — MVP Code

Drop these into the project generated from Spring Initializr
(group `com.smart`, artifact `tutor-backend`, package `com.smart.tutor`).

## One extra dependency you need

`GroqClient` uses Spring's reactive `WebClient`, which isn't in the
starters you picked (Web, Data JPA, MySQL, Validation, Lombok). Add this
to `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>
```

(Yes, this pulls in reactive-web alongside your existing MVC starter —
that's fine, it's the standard way to get `WebClient` in a servlet app;
you're not switching the whole app to reactive.)

## Files in this package, by layer

```
model/
  Student.java
  Concept.java
  ConceptPrerequisite.java
  StudentConceptMastery.java
  TutoringSession.java          <- the state machine record
  TutoringMessage.java          <- chat log with classified intent

repository/
  ConceptRepository.java
  ConceptPrerequisiteRepository.java
  StudentConceptMasteryRepository.java
  TutoringSessionRepository.java
  TutoringMessageRepository.java

service/
  MessageClassifierService.java  <- rule-based intent classifier (v1)
  KnowledgeGraphService.java     <- prerequisite walk / gap detection
  PromptBuilderService.java      <- builds system + user prompts
  GroqClient.java                <- calls Groq, parses structured JSON
  TutoringService.java           <- orchestrator: owns all state transitions

dto/
  StartSessionRequest.java
  TutoringTurnRequest.java
  TutoringTurnResponse.java
  AiTutorResponse.java           <- the JSON contract the LLM must return

controller/
  TutoringController.java        <- POST /api/tutoring/session, /message
  ConceptController.java         <- GET /api/concepts, /api/concepts/{id}/prerequisites

resources/
  application.properties         <- fill in your MySQL password + Groq key
  db/migration/dev/V10__...sql   <- seed data: 6-concept calculus/programming graph (dev only)
```

## What TutoringService actually enforces (the "backend owns the flow" rule)

- The LLM is asked to propose a `nextState`, but `TutoringService` only
  honors it if it's a legal transition for the session's current status.
  A shortcut-seeking message can never bump `hintLevel`, no matter what
  the model returns.
- `hintLevel` is capped at 3 and incremented only by the backend.
- `verificationRound` is capped at 3 rounds before the backend forces a
  `SURFACE_ONLY` verdict itself, so a confused LLM can't loop forever.
- Mastery score updates (`StudentConceptMastery`) happen only on verified
  `MASTERED` / non-mastered outcomes, never mid-hint.

## Try it end-to-end (once MySQL + Groq key are set)

```bash
# 1. Start a session (student 1, concept 5 = recursion)
curl -X POST localhost:8080/api/tutoring/session \
  -H "Content-Type: application/json" \
  -d '{"studentId":1,"conceptId":5}'

# 2. Respond to the guiding question (use the sessionId you got back)
curl -X POST localhost:8080/api/tutoring/message \
  -H "Content-Type: application/json" \
  -d '{"sessionId":1,"message":"I think it keeps calling itself until some condition stops it"}'
```

## What was added in this round

**Long-term memory, confidence gating, adaptive difficulty**
- `TutoringMessage.misconception` — AI messages now persist detected misconceptions
- `StudentMemoryContext` + `StudentContextService` — assembles strong/weak concepts,
  recent misconceptions, mastery, and learning style fresh before every AI call,
  and gets spliced into every prompt (`PromptBuilderService.toPromptSummary()`)
- Confidence gate in `TutoringService.handleVerifyingTurn` — a terminal verdict
  (MASTERED/SURFACE_ONLY/STILL_CONFUSED) is only honored if
  `confidence >= VerificationAgent.MIN_CONFIDENCE_FOR_TERMINAL_VERDICT` (0.6);
  otherwise the backend keeps verifying instead of trusting a shaky guess
- Adaptive difficulty — `PromptBuilderService.difficultyInstruction()` nudges the
  model harder/easier based on the student's mastery score for the concept

**Multi-agent refactor**
- `service/agent/AiAgent.java` — generic `run(input) -> output` interface;
  new agents can be added without touching existing ones
- `HintGeneratorAgent`, `VerificationAgent` — the old inline prompt+Groq calls
  in `TutoringService` are now agent classes; `TutoringService` just orchestrates
  state and calls agents
- `GroqClient.getStructuredResponse(...)` is now generic (`<T>`), so any agent
  can request any JSON shape, not just `AiTutorResponse`

**Quiz + Interview Question generator**
- `QuizQuestion` entity + `QuizQuestionRepository`
- `QuizPromptBuilderService`, `QuizGeneratorAgent`, `InterviewQuestionAgent`
- `QuizService` — decides which agent to call: once mastery crosses
  `InterviewQuestionAgent.MASTERY_THRESHOLD_FOR_INTERVIEW_MODE` (0.8), interview-style
  questions are generated instead of a regular quiz. Backend makes this call, not the LLM.
- `QuizController`:
  - `POST /api/quiz/generate` — `{studentId, conceptId, count, type}`
  - `GET /api/quiz/concept/{conceptId}`
  - `GET /api/quiz/student/{studentId}/concept/{conceptId}`

## Round 3 additions (the full 14-point gap list)

**Core loop hardening**
- `DifficultyEngine` — single source of truth for mastery -> difficulty, used by both prompt builders (was previously duplicated)
- `AiResponseValidator` — every `AiTutorResponse` is validated (missing fields, invalid enums, illegal state transitions, confidence range) before `TutoringService` acts on it; malformed responses fall back to a safe canned hint instead of corrupting session state
- `CheatingDetectorService` — pattern-level detection across the whole session (repeated shortcut-seeking, duplicate/copy-pasted messages, suspiciously "perfect" answers with no reasoning at hint level 0). When triggered, the backend forces extra reasoning the same way it already does for shortcut-seeking -- hint level never advances
- Confidence threshold unified at `AiResponseValidator.MIN_ACCEPTABLE_CONFIDENCE = 0.70` (previously 0.6, now matches the spec)

**New agents** (`service/agent/`)
- `KnowledgeGapAgent` + `KnowledgeGapService` — backend computes the actual weak prerequisite and path (`KnowledgeGraphService.buildRecommendedPath`), confidence is computed deterministically (`1 - mastery`), the LLM only explains *why* in natural language
- `FeedbackAgent` + `FeedbackService` — strengths/weaknesses/misconception/study-plan feedback for a concluded session, built from the full transcript
- `MisconceptionEngine` — expands a flagged misconception into WHY/WHAT/HOW plus one alternative worked example
- `LearningPathAgent` + `LearningPathService` — backend computes next concept + study order (weak-prereq redirect, or newly-unlocked concepts after mastery), LLM explains the reasoning
- `AnalyticsAgent` + `AnalyticsService` — all numbers (most-failed concepts, common misconceptions, average mastery/hints, at-risk students) are computed by the backend; the agent only narrates recommendations
- `ReportGeneratorAgent` + `ReportService` — weekly/monthly reports; numeric fields reuse `AnalyticsService`'s student dashboard, the agent only writes the study plan + prediction

**New endpoints**
- `GET /api/insights/knowledge-gap?studentId=&conceptId=`
- `GET /api/insights/feedback/{sessionId}`
- `GET /api/insights/learning-path?studentId=&conceptId=`
- `POST /api/insights/explain-misconception`
- `GET /api/analytics/teacher`, `GET /api/analytics/student/{studentId}`
- `GET /api/reports/student/{studentId}?periodType=WEEKLY|MONTHLY`

**Prompt versioning**
- `PromptVersion` entity + `PromptVersionRepository` + `PromptTemplateService`
- `PromptBuilderService.buildSystemPrompt()` now resolves via `PromptTemplateService.getActiveOrDefault(...)` — store a new version with `POST /api/prompts`, activate with `POST /api/prompts/{id}/activate`, list with `GET /api/prompts/{name}`. Falls back to the hardcoded default if nothing's configured, so this is zero-risk to the working flow.

**AI memory expansion**
- `Student` gained `preferredLanguage` and `favoriteExampleDomain`
- `StudentMemoryContext` gained `averageHintLevel`, `averageAttemptsPerSession`, `dailyStreak`, `totalStudyTimeMinutes`, plus the two new Student fields — all computed by `StudentContextService` and spliced into every prompt
- `StreakCalculator` extracted as a shared utility (used by both `AnalyticsService` and `StudentContextService`)

**RAG scaffold** (`service/rag/`) — functional end-to-end, but read the caveat
- `DocumentChunk` entity, `EmbeddingClient` interface, `SimpleHashEmbeddingClient` (⚠️ **placeholder**: a deterministic bag-of-words hash, not a real embedding model -- it lets the whole pipeline run with zero external dependencies, but retrieval quality will be mediocre. Before relying on this for real answers, implement `EmbeddingClient` against OpenAI/Cohere/a local model and swap the bean)
- `VectorStoreService` (in-memory cosine similarity -- fine for MVP scale, swap for pgvector/Pinecone at real scale), `RagIngestionService` (chunking + storage), `RetrieverService` (public entry point)
- Wired into `HintGeneratorAgent`: it retrieves top-3 chunks scoped to the concept and splices them into the hint prompt automatically
- `POST /api/rag/ingest` (`{sourceName, text, conceptId}`), `GET /api/rag/search?query=&topK=&conceptId=`

**Voice architecture** (`service/voice/`) — interfaces only, as requested
- `SpeechToTextService` / `TextToSpeechService` interfaces, `SpeechInputDTO` / `SpeechOutputDTO`
- No-op default implementations so the app still boots; `VoiceController.POST /api/voice/turn` shows the intended pipeline (audio -> STT -> `TutoringService.handleStudentTurn` unchanged -> TTS -> audio) and will throw a clear error until you wire in a real provider

## Not included yet

- Frontend chat UI (React + TS)
- `StudentController` / auth (JWT + Spring Security)
- Upgrading `MessageClassifierService` from rules to a trained model
- A real embedding provider for RAG (see caveat above) and a production vector DB at scale

## Phase 1 — Architecture refactor (foundation for the AI Learning Intelligence Platform roadmap)

Zero behavior change. Every existing endpoint and response contract is identical to before this
phase; the `curl` walkthrough above still works exactly as documented. What changed is the seams
available for later phases to attach to, without ever touching `TutoringService`'s state-machine
logic again.

**`pom.xml` added** — the project previously had no committed build file (README said "drop into
a Spring Initializr project"). Spring Boot 3.3.4, Java 21, web + webflux + data-jpa + validation +
mysql-connector-j. `spring-boot-starter-security` deliberately **not** added yet — it locks every
endpoint behind a login form the moment it's on the classpath, which would break "zero behavior
change." It arrives in Phase 7 together with the actual `SecurityFilterChain`/JWT config.

**Config split** — `application.properties` replaced with `application.yml` (profile-agnostic) +
`application-dev.yml` (today's defaults, including the fallback MySQL password, so `mvn spring-boot:run`
still works out of the box) + `application-prod.yml` (no defaults — every value must come from an
env var, `ddl-auto: validate` instead of `update`, `data.sql` never auto-runs). Default profile is `dev`.

**`LlmGateway` interface** (`service/LlmGateway.java`) — `GroqClient` now implements it.
All 10 agents (`HintGeneratorAgent`, `VerificationAgent`, `KnowledgeGapAgent`, `FeedbackAgent`,
`LearningPathAgent`, `AnalyticsAgent`, `ReportGeneratorAgent`, `QuizGeneratorAgent`,
`InterviewQuestionAgent`, `MisconceptionEngine`) depend on `LlmGateway`, not `GroqClient`, directly.
Swapping providers, or routing some calls to a cheaper/local model later, now touches one class.

**`DifficultyPolicy` interface** (`service/DifficultyPolicy.java`) — `DifficultyEngine` implements
it; `PromptBuilderService` and `QuizPromptBuilderService` depend on the interface. This is the seam
the Behavior Prediction Engine's "recommended difficulty" output plugs into (roadmap Phase 12)
without either prompt builder changing.

**`MasteryUpdatePolicy` interface** (`service/MasteryUpdatePolicy.java`) — the single most important
seam in this phase. `TutoringService.updateMastery()` used to hardcode `+0.3` on success / `-0.1` on
failure inline. That math now lives in `RuleBasedMasteryPolicy` (`@Primary` bean, identical numbers,
covered by `RuleBasedMasteryPolicyTest`). When the Neural Network / Behavior Prediction Engine exists
(roadmap Phases 5-6), a `ModelBasedMasteryPolicy` implementing the same interface replaces it —
`TutoringService` never changes again.

**`TutoringEventPublisher` + `TurnCompletedEvent`** (`event/`) — `TutoringService` fires a
`TurnCompletedEvent` at the end of every ACTIVE and VERIFYING turn. **No listener exists yet, on
purpose.** This phase only proves the event fires with the right data; Phase 2 of the roadmap adds
the `StudentBehaviorEvent` entity and a listener that persists it. Decoupling the publish call from
any consumer is the point — `TutoringService` doesn't know or care what (if anything) is listening.

### How to verify this phase

1. `mvn spring-boot:run` (dev profile is the default, so no env vars are required beyond a real
   `GROQ_API_KEY` and MySQL credentials if they differ from the dev defaults).
2. Re-run the two `curl` commands in "Try it end-to-end" above — responses should be byte-for-byte
   equivalent in shape to before this phase.
3. `mvn test -Dtest=RuleBasedMasteryPolicyTest` — confirms the extracted mastery math matches the
   original inline behavior exactly.
