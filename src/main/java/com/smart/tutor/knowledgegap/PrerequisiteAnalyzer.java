package com.smart.tutor.knowledgegap;

import com.smart.tutor.model.Concept;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.service.KnowledgeGraphService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class PrerequisiteAnalyzer {

    private final ConceptRepository conceptRepository;
    private final KnowledgeGraphService knowledgeGraphService;

    public PrerequisiteAnalyzer(ConceptRepository conceptRepository, KnowledgeGraphService knowledgeGraphService) {
        this.conceptRepository = conceptRepository;
        this.knowledgeGraphService = knowledgeGraphService;
    }

    public Result analyze(KnowledgeGapContext context) {
        Objects.requireNonNull(context, "context");

        List<KnowledgeGap> items = new ArrayList<>();

        for (String weakConcept : context.weakConcepts()) {
            Optional<Concept> conceptOpt = conceptRepository.findByName(weakConcept);
            if (conceptOpt.isEmpty()) {
                continue;
            }
            Concept concept = conceptOpt.get();
            Optional<Concept> upstreamGap = knowledgeGraphService.findWeakestUpstreamConcept(context.studentId(),
                    concept.getId());
            upstreamGap.ifPresent(prereq -> items.add(KnowledgeGap.of(KnowledgeGap.Type.PREREQUISITE_GAP,
                    prereq.getName(), prereq.getId(), KnowledgeGapScore.of(0.75),
                    KnowledgeGapConfidence.of(0.7),
                    "Unmastered prerequisite " + prereq.getName() + " blocks progress on " + concept.getName()
                            + ".")));
        }

        double confidenceValue = context.weakConcepts().isEmpty() ? 0.3 : 0.7;
        return new Result(items, KnowledgeGapConfidence.of(confidenceValue));
    }

    public record Result(List<KnowledgeGap> items, KnowledgeGapConfidence confidence) {
        public Result {
            items = items == null ? List.of() : List.copyOf(items);
            Objects.requireNonNull(confidence, "confidence");
        }
    }
}
