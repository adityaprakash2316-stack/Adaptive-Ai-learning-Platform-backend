package com.smart.tutor.knowledgegap;

import com.smart.tutor.model.Concept;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class MasteryGapAnalyzer {

    private static final double MASTERY_THRESHOLD = 0.6;

    private final ConceptRepository conceptRepository;
    private final StudentConceptMasteryRepository masteryRepository;

    public MasteryGapAnalyzer(ConceptRepository conceptRepository,
                               StudentConceptMasteryRepository masteryRepository) {
        this.conceptRepository = conceptRepository;
        this.masteryRepository = masteryRepository;
    }

    public Result analyze(KnowledgeGapContext context) {
        Objects.requireNonNull(context, "context");

        List<KnowledgeGap> items = new ArrayList<>();
        double strongAverage = averageMastery(context.studentId(), context.strongConcepts());

        for (String weakConcept : context.weakConcepts()) {
            Optional<Concept> conceptOpt = conceptRepository.findByName(weakConcept);
            if (conceptOpt.isEmpty()) {
                continue;
            }
            Concept concept = conceptOpt.get();
            double mastery = masteryFor(context.studentId(), concept.getId());
            if (mastery <= 0.0 || mastery >= MASTERY_THRESHOLD) {
                continue;
            }
            double difference = Math.max(0.0, strongAverage - mastery);
            KnowledgeGapScore severity = KnowledgeGapScore.of(MASTERY_THRESHOLD - mastery + difference * 0.2);
            items.add(KnowledgeGap.of(KnowledgeGap.Type.INCOMPLETE_MASTERY, concept.getName(), concept.getId(),
                    severity, KnowledgeGapConfidence.of(0.65),
                    "Mastery score " + String.format("%.2f", mastery) + " remains below the "
                            + MASTERY_THRESHOLD + " threshold."));
        }

        double confidenceValue = items.isEmpty() ? 0.3 : 0.65;
        return new Result(items, KnowledgeGapConfidence.of(confidenceValue));
    }

    private double averageMastery(Long studentId, List<String> conceptNames) {
        if (conceptNames.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        int count = 0;
        for (String name : conceptNames) {
            Optional<Concept> conceptOpt = conceptRepository.findByName(name);
            if (conceptOpt.isEmpty()) {
                continue;
            }
            sum += masteryFor(studentId, conceptOpt.get().getId());
            count++;
        }
        return count == 0 ? 0.0 : sum / count;
    }

    private double masteryFor(Long studentId, Long conceptId) {
        return masteryRepository.findByStudentIdAndConceptId(studentId, conceptId)
                .map(StudentConceptMastery::getMasteryScore)
                .orElse(0.0);
    }

    public record Result(List<KnowledgeGap> items, KnowledgeGapConfidence confidence) {
        public Result {
            items = items == null ? List.of() : List.copyOf(items);
            Objects.requireNonNull(confidence, "confidence");
        }
    }
}
