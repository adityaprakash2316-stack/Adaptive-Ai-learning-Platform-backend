package com.smart.tutor.repository;

import com.smart.tutor.model.ConversationAudit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests for {@link ConversationAudit} / {@link ConversationAuditRepository} (Chapter
 * 10B -- Conversation Engine, "Audit Tests" category from the chapter brief's TESTING section).
 *
 * <p>{@code ConversationAuditService} -- the service that would write these rows -- is a forward
 * dependency not included in this batch (see {@link ConversationAuditRepository}'s own javadoc),
 * so there is no service to unit-test yet with a mocked repository, the pattern {@code
 * TutorAuditServiceTest} follows in Chapter 10A. Instead, this test exercises the entity and
 * repository directly against a real (in-memory H2) JPA context via {@code @DataJpaTest},
 * confirming the mapping and query shapes are correct and ready for that service to be built
 * against once it lands.
 */
@DataJpaTest
@ActiveProfiles("test")
class ConversationAuditRepositoryTest {

    @Autowired
    private ConversationAuditRepository repository;

    private ConversationAudit audit(String conversationId, String tutorSessionId, Long studentId, int turnCount,
                                     String finalPhase) {
        ConversationAudit audit = new ConversationAudit();
        audit.setConversationId(conversationId);
        audit.setTutorSessionId(tutorSessionId);
        audit.setStudentId(studentId);
        audit.setSessionId(20L);
        audit.setTurnCount(turnCount);
        audit.setFinalPhase(finalPhase);
        return audit;
    }

    @Test
    void savePersistsAndAssignsGeneratedId() {
        ConversationAudit saved = repository.save(audit("conv-1", "tutor-1", 10L, 6, "COMPLETED"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void findByStudentIdOrderByCreatedAtDescReturnsOnlyMatchingRows() {
        repository.save(audit("conv-1", "tutor-1", 10L, 6, "COMPLETED"));
        repository.save(audit("conv-2", "tutor-2", 99L, 3, "COMPLETED"));

        List<ConversationAudit> results = repository.findByStudentIdOrderByCreatedAtDesc(10L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getConversationId()).isEqualTo("conv-1");
    }

    @Test
    void findByTutorSessionIdOrderByCreatedAtDescReturnsOnlyMatchingRows() {
        repository.save(audit("conv-1", "tutor-1", 10L, 6, "COMPLETED"));
        repository.save(audit("conv-2", "tutor-2", 99L, 3, "COMPLETED"));

        List<ConversationAudit> results = repository.findByTutorSessionIdOrderByCreatedAtDesc("tutor-2");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getConversationId()).isEqualTo("conv-2");
    }

    @Test
    void findTop50ByOrderByCreatedAtDescReturnsAllWhenFewerThan50() {
        repository.save(audit("conv-1", "tutor-1", 10L, 6, "COMPLETED"));
        repository.save(audit("conv-2", "tutor-2", 99L, 3, "COMPLETED"));

        assertThat(repository.findTop50ByOrderByCreatedAtDesc()).hasSize(2);
    }

    @Test
    void conversationIdMustBeUnique() {
        repository.saveAndFlush(audit("conv-1", "tutor-1", 10L, 6, "COMPLETED"));

        assertThatThrowsOnDuplicateConversationId();
    }

    private void assertThatThrowsOnDuplicateConversationId() {
        try {
            repository.saveAndFlush(audit("conv-1", "tutor-9", 55L, 1, "COMPLETED"));
            org.junit.jupiter.api.Assertions.fail("Expected a unique-constraint violation");
        } catch (RuntimeException expected) {
            // Any persistence exception is acceptable here -- the exact type is JPA
            // provider-specific (DataIntegrityViolationException wrapping a constraint error).
        }
    }
}
