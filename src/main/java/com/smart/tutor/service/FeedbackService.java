package com.smart.tutor.service;

import com.smart.tutor.dto.FeedbackResponse;
import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.TutoringMessageRepository;
import com.smart.tutor.repository.TutoringSessionRepository;
import com.smart.tutor.service.agent.FeedbackAgent;
import com.smart.tutor.service.agent.FeedbackAgentInput;
import com.smart.tutor.service.behavior.BehaviorLogger;
import com.smart.tutor.service.orchestration.AgentExecutionContext;
import com.smart.tutor.service.orchestration.AgentOrchestrator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("legacyFeedbackService")
public class FeedbackService {

    private final TutoringSessionRepository sessionRepository;
    private final TutoringMessageRepository messageRepository;
    private final ConceptRepository conceptRepository;
    private final StudentContextService studentContextService;
    private final FeedbackAgent feedbackAgent;
    private final AgentOrchestrator agentOrchestrator;
    private final BehaviorLogger behaviorLogger;

    public FeedbackService(TutoringSessionRepository sessionRepository,
                            TutoringMessageRepository messageRepository,
                            ConceptRepository conceptRepository,
                            StudentContextService studentContextService,
                            FeedbackAgent feedbackAgent,
                            AgentOrchestrator agentOrchestrator,
                            BehaviorLogger behaviorLogger) {
        this.sessionRepository = sessionRepository;
        this.messageRepository = messageRepository;
        this.conceptRepository = conceptRepository;
        this.studentContextService = studentContextService;
        this.feedbackAgent = feedbackAgent;
        this.agentOrchestrator = agentOrchestrator;
        this.behaviorLogger = behaviorLogger;
    }

    public FeedbackResponse generateFeedback(Long sessionId) {
        TutoringSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown session: " + sessionId));
        Concept concept = conceptRepository.findById(session.getConceptId())
                .orElseThrow(() -> new IllegalStateException("Concept missing for session " + sessionId));

        List<String> transcript = messageRepository.findBySessionIdOrderByTimestampAsc(sessionId).stream()
                .map(m -> m.getRole() + ": " + m.getMessage())
                .toList();

        StudentMemoryContext memory = studentContextService.buildContext(session.getStudentId(), concept.getId());
        FeedbackAgentInput input = new FeedbackAgentInput(concept, session, memory, transcript);
        AgentExecutionContext ctx = AgentExecutionContext.of(session.getStudentId(), sessionId, concept.getId());

        FeedbackResponse response = agentOrchestrator.execute(
                "FeedbackAgent", feedbackAgent, input, ctx,
                r -> "Feedback for session " + sessionId + " (" + session.getStatus() + ")",
                () -> {
                    FeedbackResponse fb = new FeedbackResponse();
                    fb.setStrengths(List.of("Engaged with the guiding questions"));
                    fb.setWeaknesses(List.of("Could not fully assess -- feedback generation failed"));
                    fb.setNextStudyPlan("Review " + concept.getName() + " again with fresh examples.");
                    fb.setConfidence(0.0);
                    return fb;
                });

        // Module 2: no dedicated event exists for feedback -- log the interaction directly.
        behaviorLogger.logFeedback(session.getStudentId(), sessionId, concept.getId(),
                response.getConfidence(), response.getNextStudyPlan());

        return response;
    }
}
