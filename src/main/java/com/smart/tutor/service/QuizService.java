package com.smart.tutor.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.dto.GeneratedQuestionDTO;
import com.smart.tutor.dto.QuizAiResponse;
import com.smart.tutor.event.QuizCompletedEvent;
import com.smart.tutor.event.TutoringEventPublisher;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.QuizQuestion;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.QuizQuestionRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import com.smart.tutor.service.agent.InterviewAgentInput;
import com.smart.tutor.service.agent.InterviewQuestionAgent;
import com.smart.tutor.service.agent.QuizAgentInput;
import com.smart.tutor.service.agent.QuizGeneratorAgent;
import com.smart.tutor.service.decision.DecisionEngine;
import com.smart.tutor.service.decision.TutoringAction;
import com.smart.tutor.service.orchestration.AgentExecutionContext;
import com.smart.tutor.service.orchestration.AgentOrchestrator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class QuizService {

    private final ConceptRepository conceptRepository;
    private final StudentConceptMasteryRepository masteryRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizGeneratorAgent quizGeneratorAgent;
    private final InterviewQuestionAgent interviewQuestionAgent;
    private final DecisionEngine decisionEngine;
    private final AgentOrchestrator agentOrchestrator;
    private final TutoringEventPublisher eventPublisher;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QuizService(ConceptRepository conceptRepository,
                        StudentConceptMasteryRepository masteryRepository,
                        QuizQuestionRepository quizQuestionRepository,
                        QuizGeneratorAgent quizGeneratorAgent,
                        InterviewQuestionAgent interviewQuestionAgent,
                        DecisionEngine decisionEngine,
                        AgentOrchestrator agentOrchestrator,
                        TutoringEventPublisher eventPublisher) {
        this.conceptRepository = conceptRepository;
        this.masteryRepository = masteryRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizGeneratorAgent = quizGeneratorAgent;
        this.interviewQuestionAgent = interviewQuestionAgent;
        this.decisionEngine = decisionEngine;
        this.agentOrchestrator = agentOrchestrator;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public List<QuizQuestion> generateQuiz(Long studentId, Long conceptId, int count, String requestedType) {
        Concept concept = conceptRepository.findById(conceptId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown concept: " + conceptId));
        double mastery = currentMastery(studentId, conceptId);

        // "Should generate quiz (or interview questions)?" -- DecisionEngine's call.
        TutoringAction strategy = decisionEngine.decideQuizStrategy(mastery);
        AgentExecutionContext ctx = AgentExecutionContext.of(studentId, null, conceptId);

        QuizAiResponse response;
        if (strategy == TutoringAction.GENERATE_INTERVIEW_QUESTIONS) {
            InterviewAgentInput input = new InterviewAgentInput(concept, mastery, count);
            response = agentOrchestrator.execute(
                    "InterviewQuestionAgent", interviewQuestionAgent, input, ctx,
                    r -> "Generated " + safeCount(r) + " interview questions for " + concept.getName(),
                    this::emptyQuizFallback);
        } else {
            QuizAgentInput input = new QuizAgentInput(concept, mastery, count, requestedType);
            response = agentOrchestrator.execute(
                    "QuizGeneratorAgent", quizGeneratorAgent, input, ctx,
                    r -> "Generated " + safeCount(r) + " quiz questions for " + concept.getName(),
                    this::emptyQuizFallback);
        }

        List<QuizQuestion> persisted = persist(response, concept.getId(), studentId);

        eventPublisher.publishQuizCompleted(new QuizCompletedEvent(
                studentId, conceptId, persisted.size(),
                strategy == TutoringAction.GENERATE_INTERVIEW_QUESTIONS ? "INTERVIEW" : "QUIZ",
                LocalDateTime.now()));

        return persisted;
    }

    private QuizAiResponse emptyQuizFallback() {
        QuizAiResponse fallback = new QuizAiResponse();
        fallback.setQuestions(List.of());
        fallback.setConfidence(0.0);
        fallback.setReasoning("Fallback: question generation rejected for low confidence or malformed response.");
        return fallback;
    }

    private int safeCount(QuizAiResponse r) {
        return r.getQuestions() == null ? 0 : r.getQuestions().size();
    }

    private List<QuizQuestion> persist(QuizAiResponse response, Long conceptId, Long studentId) {
        if (response.getQuestions() == null) return List.of();

        return response.getQuestions().stream().map(dto -> {
            QuizQuestion q = new QuizQuestion();
            q.setConceptId(conceptId);
            q.setStudentId(studentId);
            q.setType(parseEnumOrDefault(dto.getType(), QuizQuestion.Type.MCQ, QuizQuestion.Type.class));
            q.setDifficulty(parseEnumOrDefault(dto.getDifficulty(), QuizQuestion.Difficulty.MEDIUM, QuizQuestion.Difficulty.class));
            q.setQuestionText(dto.getQuestionText());
            q.setCorrectAnswer(dto.getCorrectAnswer());
            q.setExplanation(dto.getExplanation());
            q.setStyleTag(dto.getStyleTag());
            q.setOptionsJson(toJsonSafely(dto.getOptions()));
            return quizQuestionRepository.save(q);
        }).toList();
    }

    private double currentMastery(Long studentId, Long conceptId) {
        return masteryRepository.findByStudentIdAndConceptId(studentId, conceptId)
                .map(StudentConceptMastery::getMasteryScore)
                .orElse(0.0);
    }

    private <T extends Enum<T>> T parseEnumOrDefault(String value, T defaultValue, Class<T> type) {
        if (value == null) return defaultValue;
        try {
            return Enum.valueOf(type, value.trim().toUpperCase().replace('-', '_').replace(' ', '_'));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private String toJsonSafely(List<String> options) {
        if (options == null || options.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(options);
        } catch (Exception e) {
            return null;
        }
    }
}
