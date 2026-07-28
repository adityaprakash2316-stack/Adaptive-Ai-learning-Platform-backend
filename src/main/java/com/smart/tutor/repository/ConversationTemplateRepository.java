package com.smart.tutor.repository;

import com.smart.tutor.model.ConversationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Conversation Template Repository (Chapter 10B -- Conversation Engine).
 *
 * <p>Exposes exactly the query shape {@code ConversationManager} is written against: the first
 * active template row for a given message type, deterministically ordered by {@code id} so a
 * seeded table with multiple active variants for the same type always resolves the same way on
 * repeated calls. Mirrors {@code TutorHistoryRepository}/{@code TutorAuditRepository}'s exact
 * pattern from Chapter 10A -- a thin interface with only the finders its one caller needs.
 */
public interface ConversationTemplateRepository extends JpaRepository<ConversationTemplate, Long> {

    Optional<ConversationTemplate> findFirstByMessageTypeAndActiveTrueOrderByIdAsc(String messageType);

    List<ConversationTemplate> findByMessageTypeAndActiveTrue(String messageType);
}
