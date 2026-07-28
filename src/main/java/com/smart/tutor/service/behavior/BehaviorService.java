package com.smart.tutor.service.behavior;

import com.smart.tutor.model.StudentBehavior;
import com.smart.tutor.repository.StudentBehaviorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Behavior Service (Phase 2, Module 2).
 *
 * Owns validation (BehaviorValidator) and duplicate-prevention (Module
 * 10) before anything reaches the database. BehaviorLogger builds the
 * StudentBehavior object; this class is the only thing that saves it.
 */
@Service
public class BehaviorService {

    private static final Logger log = LoggerFactory.getLogger(BehaviorService.class);

    // A second event firing for the exact same (session, source, concept)
    // within this window is treated as a duplicate delivery, not a new
    // interaction -- Spring's ApplicationEventPublisher can redeliver on
    // certain listener configurations, and this guards against double rows.
    private static final long DEDUP_WINDOW_SECONDS = 3;

    private final StudentBehaviorRepository repository;
    private final BehaviorValidator validator;

    public BehaviorService(StudentBehaviorRepository repository, BehaviorValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @Transactional
    public Optional<StudentBehavior> record(StudentBehavior behavior) {
        log.info("BehaviorService.record() called");

        validator.validate(behavior);

        if (behavior.getSessionId() != null) {
            List<StudentBehavior> recentDuplicates = repository.findRecentDuplicateCandidates(
                    behavior.getSessionId(), behavior.getSource(), behavior.getConceptId(),
                    LocalDateTime.now().minusSeconds(DEDUP_WINDOW_SECONDS));
            if (!recentDuplicates.isEmpty()) {
                log.debug("Skipping duplicate StudentBehavior for session {} source {} (within {}s window)",
                        behavior.getSessionId(), behavior.getSource(), DEDUP_WINDOW_SECONDS);
                return Optional.empty();
            }
        }

        StudentBehavior saved = repository.save(behavior);
        log.info("Saved StudentBehavior id={}", saved.getId());
        return Optional.of(saved);
    }

    public List<StudentBehavior> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByTimestampAsc(studentId);
    }

    public List<StudentBehavior> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByTimestampAsc(sessionId);
    }

    public List<StudentBehavior> forConcept(Long conceptId) {
        return repository.findByConceptId(conceptId);
    }

    public List<StudentBehavior> forStudentAndConcept(Long studentId, Long conceptId) {
        return repository.findByStudentIdAndConceptIdOrderByTimestampAsc(studentId, conceptId);
    }

    public List<StudentBehavior> all() {
        return repository.findAll();
    }
}