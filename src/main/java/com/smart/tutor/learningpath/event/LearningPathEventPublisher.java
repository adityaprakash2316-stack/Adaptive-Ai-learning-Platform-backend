package com.smart.tutor.learningpath.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class LearningPathEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LearningPathEventPublisher.class);

    private final ApplicationEventPublisher publisher;

    public LearningPathEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStarted(LearningPathStartedEvent event) {
        log.debug("Learning path started: studentId={}", event.studentId());
        publisher.publishEvent(event);
    }

    public void publishGoalCreated(LearningGoalCreatedEvent event) {
        log.debug("Learning goal created: learningPathId={}, studentId={}, goalId={}, goalType={}",
                event.learningPathId(), event.studentId(), event.goalId(), event.goalType());
        publisher.publishEvent(event);
    }

    public void publishMilestoneCreated(LearningMilestoneCreatedEvent event) {
        log.debug("Learning milestone created: learningPathId={}, studentId={}, milestoneId={}, goalId={}",
                event.learningPathId(), event.studentId(), event.milestoneId(), event.goalId());
        publisher.publishEvent(event);
    }

    public void publishGenerated(LearningPathGeneratedEvent event) {
        log.debug("Learning path generated: learningPathId={}, studentId={}, goalCount={}, milestoneCount={}",
                event.learningPathId(), event.studentId(), event.goalCount(), event.milestoneCount());
        publisher.publishEvent(event);
    }

    public void publishStored(LearningPathStoredEvent event) {
        log.debug("Learning path stored: learningPathId={}, studentId={}", event.learningPathId(),
                event.studentId());
        publisher.publishEvent(event);
    }

    public void publishCompleted(LearningPathCompletedEvent event) {
        log.debug("Learning path completed: learningPathId={}, studentId={}", event.learningPathId(),
                event.studentId());
        publisher.publishEvent(event);
    }
}
