package com.smart.tutor.personalization;

import com.smart.tutor.model.PersonalizationHistory;
import com.smart.tutor.repository.PersonalizationHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PersonalizationHistoryService {

    private final PersonalizationHistoryRepository repository;

    public PersonalizationHistoryService(PersonalizationHistoryRepository repository) {
        this.repository = repository;
    }

    public PersonalizationHistory record(PersonalizationProfile profile) {
        PersonalizationHistory history = new PersonalizationHistory();
        history.setProfileId(profile.profileId());
        history.setStudentId(profile.studentId());
        history.setLearningStyle(profile.learningStyle());
        history.setPreferredPace(profile.preferredPace());
        history.setPreferredSessionDurationMinutes(profile.preferredSessionDurationMinutes());
        history.setPreferredDifficulty(profile.preferredDifficulty());
        history.setPreferredExplanationStyle(profile.preferredExplanationStyle());
        history.setPreferredExampleType(profile.preferredExampleType());
        history.setPreferredRevisionFrequency(profile.preferredRevisionFrequency());
        history.setPreferredAssessmentStyle(profile.preferredAssessmentStyle());
        history.setPreferredInteractionStyle(profile.preferredInteractionStyle());
        history.setMotivationPattern(profile.motivationPattern());
        history.setConfidenceValue(profile.confidenceScore().value());
        history.setConfidenceBand(profile.confidenceScore().band().name());
        history.setHeadline(profile.profileSummary().headline());
        history.setHighlights(profile.profileSummary().highlights());
        history.setGeneratedAt(profile.timestamp());
        return repository.save(history);
    }

    public List<PersonalizationHistory> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<PersonalizationHistory> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
