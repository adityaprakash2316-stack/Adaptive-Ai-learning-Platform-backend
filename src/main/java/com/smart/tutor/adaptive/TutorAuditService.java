package com.smart.tutor.adaptive;

import com.smart.tutor.model.TutorAudit;
import com.smart.tutor.repository.TutorAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Tutor Audit Service (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Fronts {@code TutorAuditRepository} the same way {@code ExecutionAuditService} fronts
 * {@code ExecutionAuditRepository} -- the chapter brief's CREATE PACKAGE list names {@code
 * TutorAudit} and {@code TutorAuditRepository} directly (Batch 1) but every audit repository in
 * this codebase gets fronted by a service, so this class closes that gap. {@link
 * #record(TutorSession, int)} maps a session's final {@link TutorState} onto a durable {@link
 * TutorAudit} row -- distinct from {@code TutorHistoryService#record} ("what happened to this
 * session") the same way {@code ExecutionAudit} is distinct from {@code ExecutionHistory} ("how
 * many lifecycle actions were applied and what did it end as").
 *
 * <p>{@code actionCount} is accepted as a parameter rather than derived from {@link
 * TutorSession#responses()} directly: a {@link TutorResponse} is recorded on every {@code
 * AdaptiveTutorEngine#execute} call including the initial {@code START}, so {@code
 * session.responses().size()} already equals the action count in this chapter's own flow, but
 * accepting it explicitly keeps this method correct even if a future caller's session was
 * reconstructed without its full response history.
 *
 * <p><b>Wiring note:</b> {@code AdaptiveTutorService} (Batch 1) does not yet call {@link
 * #record(TutorSession, int)} -- the same intentional, documented gap {@code
 * ExecutionAuditService} flags relative to {@code ExecutionPlanService} in Chapter 9F. This
 * service is otherwise complete and ready to be called with, for example, {@code
 * auditService.record(outcome.session(), outcome.session().responses().size())} inside {@code
 * AdaptiveTutorService#end}, once that wiring is a reviewed, explicit follow-up change rather
 * than a rewrite of already-delivered Batch 1 code.
 */
@Service
public class TutorAuditService {

    private final TutorAuditRepository repository;

    public TutorAuditService(TutorAuditRepository repository) {
        this.repository = repository;
    }

    public TutorAudit record(TutorSession session, int actionCount) {
        TutorState state = session.state();

        TutorAudit audit = new TutorAudit();
        audit.setTutorSessionId(session.tutorSessionId());
        audit.setStudentId(session.studentId());
        audit.setSessionId(session.sessionId());
        audit.setActionCount(actionCount);
        audit.setFinalStatus(state.status().name());
        audit.setCompletionPercentage(state.completionPercentage());
        return repository.save(audit);
    }

    public List<TutorAudit> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public List<TutorAudit> forSession(Long sessionId) {
        return repository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }

    public List<TutorAudit> recent() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
