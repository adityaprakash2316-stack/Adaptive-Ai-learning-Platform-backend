package com.smart.tutor.knowledgegap;

import com.smart.tutor.model.Concept;
import com.smart.tutor.model.StudentConceptMastery;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.StudentConceptMasteryRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ConceptRelationshipAnalyzer {

    private static final long FORGOTTEN_AFTER_DAYS = 30;
    private static final double FORGOTTEN_LOWER_BOUND = 0.3;
    private static final double FORGOTTEN_UPPER_BOUND = 0.6;

    private final ConceptRepository conceptRepository;
    private final StudentConceptMasteryRepository masteryRepository;

    public ConceptRelationshipAnalyzer(ConceptRepository conceptRepository,
                                        StudentConceptMasteryRepository masteryRepository) {
        this.conceptRepository = conceptRepository;
        this.masteryRepository = masteryRepository;
    }

    public Result analyze(KnowledgeGapContext context) {
        Objects.requireNonNull(context, "context");

        List<KnowledgeGap> missingConcepts = new ArrayList<>();
        List<KnowledgeGap> forgottenConcepts = new ArrayList<>();

        Set<String> knownConceptNames = Set.copyOf(context.strongConcepts());
        Set<String> subjects = context.strongConcepts().stream()
                .map(conceptRepository::findByName)
                .flatMap(Optional::stream)
                .map(Concept::getSubject)
                .collect(Collectors.toSet());

        List<StudentConceptMastery> masteries = masteryRepository.findByStudentId(context.studentId());
        Set<Long> masteredConceptIds = masteries.stream().map(StudentConceptMastery::getConceptId)
                .collect(Collectors.toSet());

        for (String subject : subjects) {
            for (Concept concept : conceptRepository.findBySubject(subject)) {
                if (knownConceptNames.contains(concept.getName())) {
                    continue;
                }
                if (!masteredConceptIds.contains(concept.getId())) {
                    missingConcepts.add(KnowledgeGap.of(KnowledgeGap.Type.MISSING_CONCEPT, concept.getName(),
                            concept.getId(), KnowledgeGapScore.of(0.55), KnowledgeGapConfidence.of(0.5),
                            "No mastery record found for " + concept.getName()
                                    + ", related to subject " + subject + "."));
                }
            }
        }

        LocalDateTime now = LocalDateTime.now();
        for (StudentConceptMastery mastery : masteries) {
            if (mastery.getMasteryScore() == null || mastery.getLastPracticed() == null) {
                continue;
            }
            long daysSincePracticed = ChronoUnit.DAYS.between(mastery.getLastPracticed(), now);
            if (daysSincePracticed < FORGOTTEN_AFTER_DAYS) {
                continue;
            }
            if (mastery.getMasteryScore() < FORGOTTEN_LOWER_BOUND || mastery.getMasteryScore() > FORGOTTEN_UPPER_BOUND) {
                continue;
            }
            conceptRepository.findById(mastery.getConceptId()).ifPresent(concept -> forgottenConcepts.add(
                    KnowledgeGap.of(KnowledgeGap.Type.FORGOTTEN_CONCEPT, concept.getName(), concept.getId(),
                            KnowledgeGapScore.of(0.5), KnowledgeGapConfidence.of(0.55),
                            "Not practiced in " + daysSincePracticed + " days despite moderate mastery.")));
        }

        double confidenceValue = missingConcepts.isEmpty() && forgottenConcepts.isEmpty() ? 0.3 : 0.6;
        return new Result(missingConcepts, forgottenConcepts, KnowledgeGapConfidence.of(confidenceValue));
    }

    public record Result(List<KnowledgeGap> missingConcepts, List<KnowledgeGap> forgottenConcepts,
                          KnowledgeGapConfidence confidence) {
        public Result {
            missingConcepts = missingConcepts == null ? List.of() : List.copyOf(missingConcepts);
            forgottenConcepts = forgottenConcepts == null ? List.of() : List.copyOf(forgottenConcepts);
            Objects.requireNonNull(confidence, "confidence");
        }
    }
}
