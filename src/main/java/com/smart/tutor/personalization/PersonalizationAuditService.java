package com.smart.tutor.personalization;

import com.smart.tutor.model.PersonalizationAudit;
import com.smart.tutor.repository.PersonalizationAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class PersonalizationAuditService {

    private final PersonalizationAuditRepository repository;

    public PersonalizationAuditService(PersonalizationAuditRepository repository) {
        this.repository = repository;
    }

    public PersonalizationAudit record(String profileId, PersonalizationContext context, PersonalizationResult result) {
        Objects.requireNonNull(profileId, "profileId");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(result, "result");

        PersonalizationAudit audit = new PersonalizationAudit();
        audit.setProfileId(profileId);
        audit.setStudentId(context.studentId());
        audit.setTutorSessionCount(context.tutorSessions().size());
        audit.setInteractionCount(context.interactions().size());
        audit.setFeedbackCount(context.feedbackEntries().size());
        audit.setAdaptationCount(context.adaptations().size());
        audit.setBehaviorCount(context.behaviorTimeline().size());
        audit.setAnalyticsInsightCount(context.analyticsInsightCount());
        audit.setPreferenceCount(result.preferences().size());
        return repository.save(audit);
    }

    public List<PersonalizationAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<PersonalizationAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
