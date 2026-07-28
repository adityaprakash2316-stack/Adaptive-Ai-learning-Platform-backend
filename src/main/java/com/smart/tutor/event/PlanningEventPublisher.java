package com.smart.tutor.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Planning Event Publisher (Chapter 9E -- Execution Planning Engine).
 *
 * <p>Thin, one-method-per-event façade over Spring's {@link ApplicationEventPublisher} --
 * mirrors {@code StrategyEventPublisher}'s shape exactly, so {@code ExecutionPlanningService}
 * never depends on the Spring eventing API directly and every planning lifecycle event has a
 * single, discoverable publish call site. Each {@code publishX} method also logs at debug
 * level, which is where the event visibility the brief's GENERATE EVENTS section asks for
 * actually shows up in practice, since no listener ships in this chapter.
 */
@Component
public class PlanningEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PlanningEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public PlanningEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(PlanningStartedEvent event) {
        log.debug("Planning started: studentId={}, sessionId={}, strategyId={}",
                event.studentId(), event.sessionId(), event.strategyId());
        publisher.publishEvent(event);
    }

    public void publishStored(PlanningStoredEvent event) {
        log.debug("Planning stored: blueprintId={}, studentId={}", event.blueprintId(), event.studentId());
        publisher.publishEvent(event);
    }

    public void publishAudited(PlanningAuditedEvent event) {
        log.debug("Planning audited: blueprintId={}, findingCount={}", event.blueprintId(), event.findingCount());
        publisher.publishEvent(event);
    }

    public void publishCompleted(PlanningCompletedEvent event) {
        log.debug("Planning completed: blueprintId={}, studentId={}, selectedStrategy={}",
                event.blueprintId(), event.studentId(), event.selectedStrategy());
        publisher.publishEvent(event);
    }

    public void publishFailed(PlanningFailedEvent event) {
        log.debug("Planning failed: studentId={}, sessionId={}, reason={}",
                event.studentId(), event.sessionId(), event.reason());
        publisher.publishEvent(event);
    }
}
