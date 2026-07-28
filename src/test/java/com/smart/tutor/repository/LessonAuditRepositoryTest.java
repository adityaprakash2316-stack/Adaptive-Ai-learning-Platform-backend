package com.smart.tutor.repository;

import com.smart.tutor.model.LessonAudit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests for {@link LessonAudit} / {@link LessonAuditRepository} (Chapter 10C -- Lesson
 * Delivery Engine, "Audit Tests" category from the chapter brief's TESTING section).
 *
 * <p>A future {@code LessonAuditService} -- the service that would write these rows -- is a
 * forward dependency not included in this batch (see {@link LessonAuditRepository}'s own
 * javadoc), so there is no service to unit-test yet with a mocked repository, the pattern {@code
 * ConversationAuditRepositoryTest} follows in Chapter 10B. Instead, this test exercises the
 * entity and repository directly against a real (in-memory H2) JPA context via {@code
 * @DataJpaTest}, confirming the mapping and query shapes are correct and ready for that service
 * to be built against once it lands.
 */
@DataJpaTest
@ActiveProfiles("test")
class LessonAuditRepositoryTest {

    @Autowired
    private LessonAuditRepository repository;

    private LessonAudit audit(String tutorSessionId, Long studentId, int deliveryCount, String finalLessonType) {
        LessonAudit audit = new LessonAudit();
        audit.setTutorSessionId(tutorSessionId);
        audit.setStudentId(studentId);
        audit.setSessionId(20L);
        audit.setDeliveryCount(deliveryCount);
        audit.setFinalLessonType(finalLessonType);
        return audit;
    }

    @Test
    void savePersistsAndAssignsGeneratedId() {
        LessonAudit saved = repository.save(audit("tutor-1", 10L, 6, "SESSION_COMPLETION"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void findByStudentIdOrderByCreatedAtDescReturnsOnlyMatchingRows() {
        repository.save(audit("tutor-1", 10L, 6, "SESSION_COMPLETION"));
        repository.save(audit("tutor-2", 99L, 3, "SESSION_COMPLETION"));

        List<LessonAudit> results = repository.findByStudentIdOrderByCreatedAtDesc(10L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTutorSessionId()).isEqualTo("tutor-1");
    }

    @Test
    void findByTutorSessionIdOrderByCreatedAtDescReturnsOnlyMatchingRows() {
        repository.save(audit("tutor-1", 10L, 6, "SESSION_COMPLETION"));
        repository.save(audit("tutor-2", 99L, 3, "SESSION_COMPLETION"));

        List<LessonAudit> results = repository.findByTutorSessionIdOrderByCreatedAtDesc("tutor-2");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTutorSessionId()).isEqualTo("tutor-2");
    }

    @Test
    void findTop50ByOrderByCreatedAtDescReturnsAllWhenFewerThan50() {
        repository.save(audit("tutor-1", 10L, 6, "SESSION_COMPLETION"));
        repository.save(audit("tutor-2", 99L, 3, "SESSION_COMPLETION"));

        assertThat(repository.findTop50ByOrderByCreatedAtDesc()).hasSize(2);
    }

    @Test
    void tutorSessionIdMustBeUnique() {
        repository.saveAndFlush(audit("tutor-1", 10L, 6, "SESSION_COMPLETION"));

        assertThatThrowsOnDuplicateTutorSessionId();
    }

    private void assertThatThrowsOnDuplicateTutorSessionId() {
        try {
            repository.saveAndFlush(audit("tutor-1", 55L, 1, "SESSION_COMPLETION"));
            org.junit.jupiter.api.Assertions.fail("Expected a unique-constraint violation");
        } catch (RuntimeException expected) {
            // Any persistence exception is acceptable here -- the exact type is JPA
            // provider-specific (DataIntegrityViolationException wrapping a constraint error).
        }
    }
}
