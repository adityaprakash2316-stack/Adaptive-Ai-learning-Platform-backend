package com.smart.tutor.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Execution Event Publisher (Chapter 9F -- Execution Plan Generator).
 *
 * <p>Thin, one-method-per-event facade over Spring's {@link ApplicationEventPublisher} --
 * mirrors {@code PlanningEventPublisher}'s shape exactly, so {@code ExecutionPlanService} never
 * depends on the Spring eventing API directly and every execution-plan lifecycle event has a
 * single, discoverable publish call site. Each {@code publishX} method also logs at debug level,
 * which is where the event visibility the brief's GENERATE EVENTS section asks for actually
 * shows up in practice, since no listener ships in this chapter.
 *
 * <p>Method names and signatures match exactly what {@code ExecutionPlanService} (Batch 1)
 * already calls: {@link #publishStarted}, {@link #publishGenerated}, {@link #publishValidated},
 * {@link #publishStored}, {@link #publishAudited}, {@link #publishFailed}.
 */
@Component
public class ExecutionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ExecutionEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public ExecutionEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(ExecutionPlanGenerationStartedEvent event) {
        log.debug("Execution plan generation started: studentId={}, sessionId={}, blueprintId={}",
                event.studentId(), event.sessionId(), event.blueprintId());
        publisher.publishEvent(event);
    }

    public void publishGenerated(ExecutionPlanGeneratedEvent event) {
        log.debug("Execution plan generated: executionPlanId={}, studentId={}, stepCount={}",
                event.executionPlanId(), event.studentId(), event.stepCount());
        publisher.publishEvent(event);
    }

    public void publishValidated(ExecutionPlanValidatedEvent event) {
        log.debug("Execution plan validated: executionPlanId={}, valid={}, issueCount={}",
                event.executionPlanId(), event.valid(), event.issueCount());
        publisher.publishEvent(event);
    }

    public void publishStored(ExecutionPlanStoredEvent event) {
        log.debug("Execution plan stored: executionPlanId={}, studentId={}",
                event.executionPlanId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishAudited(ExecutionPlanAuditedEvent event) {
        log.debug("Execution plan audited: executionPlanId={}, findingCount={}",
                event.executionPlanId(), event.findingCount());
        publisher.publishEvent(event);
    }

    public void publishFailed(ExecutionPlanGenerationFailedEvent event) {
        log.debug("Execution plan generation failed: studentId={}, sessionId={}, reason={}",
                event.studentId(), event.sessionId(), event.reason());
        publisher.publishEvent(event);
    }
}
