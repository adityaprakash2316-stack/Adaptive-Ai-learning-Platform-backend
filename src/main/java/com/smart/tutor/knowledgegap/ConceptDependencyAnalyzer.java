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
public class ConceptDependencyAnalyzer {

    private final ConceptRepository conceptRepository;
    private final KnowledgeGraphService knowledgeGraphService;

    public ConceptDependencyAnalyzer(ConceptRepository conceptRepository,
                                      KnowledgeGraphService knowledgeGraphService) {
        this.conceptRepository = conceptRepository;
        this.knowledgeGraphService = knowledgeGraphService;
    }

    public Result analyze(KnowledgeGapContext context) {
        Objects.requireNonNull(context, "context");

        List<Finding> findings = new ArrayList<>();

        for (String weakConcept : context.weakConcepts()) {
            Optional<Concept> conceptOpt = conceptRepository.findByName(weakConcept);
            if (conceptOpt.isEmpty()) {
                continue;
            }
            Concept concept = conceptOpt.get();
            List<Concept> unmasteredChain = knowledgeGraphService.buildRecommendedPath(context.studentId(),
                    concept.getId());
            if (unmasteredChain.isEmpty()) {
                continue;
            }
            List<String> chainNames = unmasteredChain.stream().map(Concept::getName).toList();
            KnowledgeGapScore severity = KnowledgeGapScore.of(0.4 + Math.min(0.5, chainNames.size() * 0.1));
            findings.add(new Finding(concept.getName(), chainNames, severity));
        }

        double confidenceValue = findings.isEmpty() ? 0.3 : 0.65;
        return new Result(findings, KnowledgeGapConfidence.of(confidenceValue));
    }

    public record Finding(String conceptName, List<String> unmasteredDependencyChain, KnowledgeGapScore severity) {
        public Finding {
            Objects.requireNonNull(conceptName, "conceptName");
            unmasteredDependencyChain = unmasteredDependencyChain == null
                    ? List.of() : List.copyOf(unmasteredDependencyChain);
            Objects.requireNonNull(severity, "severity");
        }
    }

    public record Result(List<Finding> items, KnowledgeGapConfidence confidence) {
        public Result {
            items = items == null ? List.of() : List.copyOf(items);
            Objects.requireNonNull(confidence, "confidence");
        }
    }
}
