package com.smart.tutor.service.memory;

import com.smart.tutor.dto.StudentMemoryContext;
import com.smart.tutor.dto.memory.BehaviorMemory;
import com.smart.tutor.dto.memory.KnowledgeMemory;
import com.smart.tutor.dto.memory.LearningMemory;
import com.smart.tutor.dto.memory.LongTermMemory;
import com.smart.tutor.dto.memory.MemoryContext;
import com.smart.tutor.dto.memory.ShortTermMemory;
import com.smart.tutor.model.TutoringSession;
import com.smart.tutor.service.StudentContextService;
import org.springframework.stereotype.Service;

/**
 * Memory Manager (Phase 2, Chapter 4 / Module 9 memory optimization).
 *
 * The single entry point for the five specialized memories described in
 * Chapter 4. Deliberately does NOT re-query the database itself: it
 * delegates to the already-tested StudentContextService.buildContext()
 * for raw data assembly, then partitions the result into ShortTermMemory /
 * LongTermMemory / BehaviorMemory / KnowledgeMemory / LearningMemory with
 * every field owned by exactly one layer (see each layer's javadoc). This
 * keeps StudentContextService and StudentMemoryContext exactly as they
 * were -- every existing caller of buildContext() / toPromptSummary()
 * keeps working unchanged -- while giving new callers (dashboards, a
 * future memory-inspector API, leaner per-turn prompts) a structured,
 * de-duplicated view instead of one 25-field flat object.
 */
@Service
public class MemoryManager {

    private final StudentContextService studentContextService;

    public MemoryManager(StudentContextService studentContextService) {
        this.studentContextService = studentContextService;
    }

    /** Assembles all five memory layers for a student/concept pair, with no session-specific detail. */
    public MemoryContext load(Long studentId, Long currentConceptId) {
        return load(studentContextService.buildContext(studentId, currentConceptId), null);
    }

    /** Same as load(studentId, conceptId), but also folds in the live session's hint level / attempt count into ShortTermMemory. */
    public MemoryContext loadForSession(TutoringSession session) {
        StudentMemoryContext raw = studentContextService.buildContext(session.getStudentId(), session.getConceptId());
        return load(raw, session);
    }

    private MemoryContext load(StudentMemoryContext raw, TutoringSession session) {
        ShortTermMemory shortTerm = new ShortTermMemory(
                raw.getStudentId(),
                session != null ? session.getConceptId() : null,
                raw.getCurrentConceptMastery(),
                raw.getRecentMisconceptions(),
                session != null ? session.getHintLevel() : null,
                session != null ? session.getAttemptCount() : null);

        LongTermMemory longTerm = new LongTermMemory(
                raw.getStudentId(),
                raw.getTotalSessions(),
                raw.getTotalPastAttempts(),
                raw.getDailyStreak(),
                raw.getTotalStudyTimeMinutes(),
                null, // study frequency lives on StudentLearningProfile, not the raw context -- left null when unavailable rather than duplicated via studyPatternSummary parsing
                raw.getStudyPatternSummary());

        BehaviorMemory behavior = new BehaviorMemory(
                raw.getStudentId(),
                raw.getAverageHintLevel(),
                raw.getAverageAttemptsPerSession(),
                raw.getMotivationScore(),
                raw.getPersistenceScore(),
                raw.getRecentSuccesses());

        KnowledgeMemory knowledge = new KnowledgeMemory(
                raw.getStudentId(),
                raw.getStrongConcepts(),
                raw.getWeakConcepts(),
                raw.getAverageQuizScore(),
                raw.getAverageVerificationScore(),
                raw.getMasteryTrend());

        LearningMemory learning = new LearningMemory(
                raw.getStudentId(),
                raw.getLearningStyle(),
                raw.getObservedLearningStyle(),
                raw.getPreferredLanguage(),
                raw.getFavoriteExampleDomain(),
                raw.getReasoningScore(),
                raw.getConfidenceTrend(),
                raw.getLearningVelocity(),
                raw.getMemoryRetentionScore());

        return new MemoryContext(shortTerm, longTerm, behavior, knowledge, learning);
    }
}
