package com.smart.tutor.difficulty.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DifficultyEventPublisherTest {

    @Mock
    private ApplicationEventPublisher publisher;

    private DifficultyEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {
        eventPublisher = new DifficultyEventPublisher(publisher);
    }

    @Test
    void publishStartedForwardsEventToApplicationEventPublisher() {
        DifficultyEvaluationStartedEvent event = new DifficultyEvaluationStartedEvent(1L);

        eventPublisher.publishStarted(event);

        verify(publisher).publishEvent(event);
    }

    @Test
    void publishCalculatedForwardsEventToApplicationEventPublisher() {
        DifficultyCalculatedEvent event = new DifficultyCalculatedEvent("difficulty-1", 1L, "MODERATE");

        eventPublisher.publishCalculated(event);

        verify(publisher).publishEvent(event);
    }

    @Test
    void publishStoredForwardsEventToApplicationEventPublisher() {
        DifficultyStoredEvent event = new DifficultyStoredEvent("difficulty-1", 1L);

        eventPublisher.publishStored(event);

        verify(publisher).publishEvent(event);
    }

    @Test
    void publishCompletedForwardsEventToApplicationEventPublisher() {
        DifficultyCompletedEvent event = new DifficultyCompletedEvent("difficulty-1", 1L);

        eventPublisher.publishCompleted(event);

        verify(publisher).publishEvent(event);
    }
}
