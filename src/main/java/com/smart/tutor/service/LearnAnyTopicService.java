package com.smart.tutor.service;

import com.smart.tutor.dto.TutoringTurnResponse;
import com.smart.tutor.model.Concept;
import com.smart.tutor.repository.ConceptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Learning Planner Mode 1: "Learn Any Topic". The student types a free-text
 * topic name; this resolves (or lazily creates) a matching Concept and
 * hands off into the exact same TutoringService.startSession chain the AI
 * Tutor page already uses -- this service's only job is turning free text
 * into a real conceptId, same pattern DocumentUploadService and
 * SemesterLearningService use for their own topics.
 */
@Service
public class LearnAnyTopicService {

    private static final String DEFAULT_DIFFICULTY = "MEDIUM";
    private static final String FREE_TEXT_SUBJECT = "general";

    private final ConceptRepository conceptRepository;
    private final TutoringService tutoringService;

    public LearnAnyTopicService(ConceptRepository conceptRepository, TutoringService tutoringService) {
        this.conceptRepository = conceptRepository;
        this.tutoringService = tutoringService;
    }

    @Transactional
    public TutoringTurnResponse learn(Long studentId, String topicName) {
        String normalized = topicName.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Topic name must not be blank");
        }

        Concept concept = conceptRepository.findByName(normalized).orElseGet(() -> {
            Concept fresh = new Concept();
            fresh.setName(normalized);
            fresh.setDescription("Auto-created from a student's free-text \"Learn Any Topic\" request.");
            fresh.setDifficulty(DEFAULT_DIFFICULTY);
            fresh.setSubject(FREE_TEXT_SUBJECT);
            return conceptRepository.save(fresh);
        });

        return tutoringService.startSession(studentId, concept.getId());
    }
}