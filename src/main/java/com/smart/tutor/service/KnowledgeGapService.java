package com.smart.tutor.service;

import com.smart.tutor.dto.KnowledgeGapResponse;
import com.smart.tutor.dto.ReasonResponse;
import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.model.Concept;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import com.smart.tutor.service.agent.KnowledgeGapAgent;
import com.smart.tutor.service.agent.KnowledgeGapAgentInput;
import com.smart.tutor.service.orchestration.AgentExecutionContext;
import com.smart.tutor.service.orchestration.AgentOrchestrator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service("legacyKnowledgeGapService")
public class KnowledgeGapService {

    private final ConceptRepository conceptRepository;
    private final StudentConceptMasteryRepository masteryRepository;
    private final KnowledgeGraphService knowledgeGraphService;
    private final StudentContextService studentContextService;
    private final KnowledgeGapAgent knowledgeGapAgent;
    private final AgentOrchestrator agentOrchestrator;

    public KnowledgeGapService(ConceptRepository conceptRepository,
                                StudentConceptMasteryRepository masteryRepository,
                                KnowledgeGraphService knowledgeGraphService,
                                StudentContextService studentContextService,
                                KnowledgeGapAgent knowledgeGapAgent,
                                AgentOrchestrator agentOrchestrator) {
        this.conceptRepository = conceptRepository;
        this.masteryRepository = masteryRepository;
        this.knowledgeGraphService = knowledgeGraphService;
        this.studentContextService = studentContextService;
        this.knowledgeGapAgent = knowledgeGapAgent;
        this.agentOrchestrator = agentOrchestrator;
    }

    public KnowledgeGapResponse analyze(Long studentId, Long conceptId) {
        Concept target = conceptRepository.findById(conceptId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown concept: " + conceptId));

        Optional<Concept> weakest = knowledgeGraphService.findWeakestUpstreamConcept(studentId, conceptId);
        List<Concept> path = knowledgeGraphService.buildRecommendedPath(studentId, conceptId);
        StudentMemoryContext memory = studentContextService.buildContext(studentId, conceptId);

        // Backend computes confidence deterministically -- never trusts the LLM for this number.
        double confidence = weakest
                .map(c -> masteryRepository.findByStudentIdAndConceptId(studentId, c.getId())
                        .map(m -> 1.0 - m.getMasteryScore())
                        .orElse(1.0))
                .orElse(1.0);

        KnowledgeGapAgentInput input = new KnowledgeGapAgentInput(target, memory, weakest.orElse(null), path);
        AgentExecutionContext ctx = AgentExecutionContext.of(studentId, null, conceptId);

        ReasonResponse reasonResponse = agentOrchestrator.execute(
                "KnowledgeGapAgent", knowledgeGapAgent, input, ctx,
                r -> "Weak concept: " + weakest.map(Concept::getName).orElse("none"),
                () -> {
                    ReasonResponse fb = new ReasonResponse();
                    fb.setReason(weakest.isPresent()
                            ? "Mastering " + weakest.get().getName() + " first will make " + target.getName() + " much easier to understand."
                            : "No prerequisite gap detected -- the student is ready for " + target.getName() + " directly.");
                    fb.setConfidence(0.0);
                    return fb;
                });

        KnowledgeGapResponse response = new KnowledgeGapResponse();
        response.setWeakConcept(weakest.map(Concept::getName).orElse(null));
        response.setConfidence(Math.round(confidence * 100.0) / 100.0);
        response.setReason(reasonResponse.getReason());
        response.setRecommendedPath(path.stream().map(Concept::getName).toList());
        return response;
    }
}
