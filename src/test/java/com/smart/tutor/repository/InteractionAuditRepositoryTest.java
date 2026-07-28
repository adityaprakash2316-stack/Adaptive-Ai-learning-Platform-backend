package com.smart.tutor.repository;

import com.smart.tutor.model.InteractionAudit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests for {@link InteractionAudit} / {@link InteractionAuditRepository} (Chapter 10D
 * -- Student Interaction Engine, "Audit Tests" category from the chapter brief's TESTING section).
 *
 * <p>A future {@code InteractionAuditService} -- the service that would write these rows once
 * interaction processing reaches {@code InteractionState.InteractionPhase#COMPLETED} -- is a
 * forward dependency not included in this batch (see {@link InteractionAuditRepository}'s own
 * javadoc), so there is no service to unit-test yet with a mocked repository, the same posture
 * {@code LessonAuditRepositoryTest} took in Chapter 10C. Instead, this test exercises the entity
 * and repository directly against a real (in-memory H2) JPA context via {@code @DataJpaTest},
 * confirming the mapping and query shapes are correct and ready for that service to be built
 * against once it lands.
 */
@DataJpaTest
@ActiveProfiles("test")
class InteractionAuditRepositoryTest {

    @Autowired
    private InteractionAuditRepository repository;

    private InteractionAudit audit(String tutorSessionId, Long studentId, int interactionCount,
                                    String finalCorrectness) {
        InteractionAudit audit = new InteractionAudit();
        audit.setTutorSessionId(tutorSessionId);
        audit.setStudentId(studentId);
        audit.setSessionId(20L);
        audit.setInteractionCount(interactionCount);
        audit.setAverageInteractionScore(0.8);
        audit.setCorrectCount(interactionCount - 1);
        audit.setIncorrectCount(1);
        audit.setPartialCount(0);
        audit.setSkippedCount(0);
        audit.setFinalCorrectness(finalCorrectness);
        return audit;
    }

    @Test
    void savePersistsAndAssignsGeneratedId() {
        InteractionAudit saved = repository.save(audit("tutor-1", 10L, 6, "CORRECT"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void findByStudentIdOrderByCreatedAtDescReturnsOnlyMatchingRows() {
        repository.save(audit("tutor-1", 10L, 6, "CORRECT"));
        repository.save(audit("tutor-2", 99L, 3, "INCORRECT"));

        List<InteractionAudit> results = repository.findByStudentIdOrderByCreatedAtDesc(10L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTutorSessionId()).isEqualTo("tutor-1");
    }

    @Test
    void findByTutorSessionIdOrderByCreatedAtDescReturnsOnlyMatchingRows() {
        repository.save(audit("tutor-1", 10L, 6, "CORRECT"));
        repository.save(audit("tutor-2", 99L, 3, "INCORRECT"));

        List<InteractionAudit> results = repository.findByTutorSessionIdOrderByCreatedAtDesc("tutor-2");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTutorSessionId()).isEqualTo("tutor-2");
    }

    @Test
    void findTop50ByOrderByCreatedAtDescReturnsAllWhenFewerThan50() {
        repository.save(audit("tutor-1", 10L, 6, "CORRECT"));
        repository.save(audit("tutor-2", 99L, 3, "INCORRECT"));

        assertThat(repository.findTop50ByOrderByCreatedAtDesc()).hasSize(2);
    }

    @Test
    void tutorSessionIdMustBeUnique() {
        repository.saveAndFlush(audit("tutor-1", 10L, 6, "CORRECT"));

        assertThatThrowsOnDuplicateTutorSessionId();
    }

    private void assertThatThrowsOnDuplicateTutorSessionId() {
        try {
            repository.saveAndFlush(audit("tutor-1", 55L, 1, "INCORRECT"));
            org.junit.jupiter.api.Assertions.fail("Expected a unique-constraint violation");
        } catch (RuntimeException expected) {
            // Any persistence exception is acceptable here -- the exact type is JPA
            // provider-specific (DataIntegrityViolationException wrapping a constraint error).
        }
    }
}
