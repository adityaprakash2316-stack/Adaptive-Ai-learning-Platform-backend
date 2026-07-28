package com.smart.tutor.service;

import com.smart.tutor.dto.LearningPathResponse;
import com.smart.tutor.dto.ReasonResponse;
import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.event.LearningPathChangedEvent;
import com.smart.tutor.event.TutoringEventPublisher;
import com.smart.tutor.model.Concept;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import com.smart.tutor.service.agent.LearningPathAgent;
import com.smart.tutor.service.agent.LearningPathAgentInput;
import com.smart.tutor.service.behavior.BehaviorLogger;
import com.smart.tutor.service.orchestration.AgentExecutionContext;
import com.smart.tutor.service.orchestration.AgentOrchestrator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LearningPathService {

    private static final double MASTERY_THRESHOLD = 0.6;

    private final ConceptRepository conceptRepository;
    private final StudentConceptMasteryRepository masteryRepository;
    private final KnowledgeGraphService knowledgeGraphService;
    private final StudentContextService studentContextService;
    private final LearningPathAgent learningPathAgent;
    private final AgentOrchestrator agentOrchestrator;
    private final TutoringEventPublisher eventPublisher;
    private final BehaviorLogger behaviorLogger;

    public LearningPathService(ConceptRepository conceptRepository,
                                StudentConceptMasteryRepository masteryRepository,
                                KnowledgeGraphService knowledgeGraphService,
                                StudentContextService studentContextService,
                                LearningPathAgent learningPathAgent,
                                AgentOrchestrator agentOrchestrator,
                                TutoringEventPublisher eventPublisher,
                                BehaviorLogger behaviorLogger) {
        this.conceptRepository = conceptRepository;
        this.masteryRepository = masteryRepository;
        this.knowledgeGraphService = knowledgeGraphService;
        this.studentContextService = studentContextService;
        this.learningPathAgent = learningPathAgent;
        this.agentOrchestrator = agentOrchestrator;
        this.eventPublisher = eventPublisher;
        this.behaviorLogger = behaviorLogger;
    }

    public LearningPathResponse recommendNext(Long studentId, Long currentConceptId) {
        Concept current = conceptRepository.findById(currentConceptId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown concept: " + currentConceptId));

        double currentMastery = masteryRepository.findByStudentIdAndConceptId(studentId, currentConceptId)
                .map(m -> m.getMasteryScore()).orElse(0.0);

        Concept next;
        List<Concept> studyOrder;

        if (currentMastery < MASTERY_THRESHOLD) {
            // Not mastered yet -- backend redirects to the weakest prerequisite, if any.
            Optional<Concept> weakest = knowledgeGraphService.findWeakestUpstreamConcept(studentId, currentConceptId);
            studyOrder = knowledgeGraphService.buildRecommendedPath(studentId, currentConceptId);
            next = weakest.orElse(current);
        } else {
            // Mastered -- backend looks at what unlocks next.
            List<Concept> unlocked = knowledgeGraphService.findUnlockedConcepts(studentId, currentConceptId);
            next = unlocked.isEmpty() ? null : unlocked.get(0);
            studyOrder = unlocked;
        }

        StudentMemoryContext memory = studentContextService.buildContext(studentId, currentConceptId);
        LearningPathAgentInput input = new LearningPathAgentInput(current, next, studyOrder, memory);
        AgentExecutionContext ctx = AgentExecutionContext.of(studentId, null, currentConceptId);

        ReasonResponse reasonResponse = agentOrchestrator.execute(
                "LearningPathAgent", learningPathAgent, input, ctx,
                r -> "Next concept: " + (next != null ? next.getName() : "path complete"),
                () -> {
                    ReasonResponse fb = new ReasonResponse();
                    fb.setReason(next != null
                            ? "Moving on to " + next.getName() + " builds directly on what's already mastered."
                            : "All prerequisites are in good shape -- keep practicing at the current level.");
                    fb.setConfidence(0.0);
                    return fb;
                });

        boolean pathChanged = next != null && !next.getId().equals(currentConceptId);
        if (pathChanged) {
            eventPublisher.publishLearningPathChanged(new LearningPathChangedEvent(
                    studentId, currentConceptId, next.getId(), LocalDateTime.now()));
        }

        // Module 2: every recommendation check is loggable, not just the ones
        // that change the path (LearningPathChangedEvent only fires on change).
        behaviorLogger.logLearningPathDecision(studentId, currentConceptId, reasonResponse.getConfidence(),
                pathChanged ? "PATH_CHANGED" : "PATH_UNCHANGED", reasonResponse.getReason());

        LearningPathResponse response = new LearningPathResponse();
        response.setNextConcept(next != null ? next.getName() : null);
        response.setReason(reasonResponse.getReason());
        response.setStudyOrder(studyOrder.stream().map(Concept::getName).toList());
        return response;
    }
}
