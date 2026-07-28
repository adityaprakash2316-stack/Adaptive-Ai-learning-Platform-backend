package com.smart.tutor.knowledgegap.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KnowledgeGapEventPublisherTest {

    @Mock
    private ApplicationEventPublisher publisher;

    private KnowledgeGapEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {
        eventPublisher = new KnowledgeGapEventPublisher(publisher);
    }

    @Test
    void publishStartedForwardsEventToApplicationEventPublisher() {
        KnowledgeGapDetectionStartedEvent event = new KnowledgeGapDetectionStartedEvent(1L);

        eventPublisher.publishStarted(event);

        verify(publisher).publishEvent(event);
    }

    @Test
    void publishDetectedForwardsEventToApplicationEventPublisher() {
        KnowledgeGapDetectedEvent event = new KnowledgeGapDetectedEvent("gap-1", 1L, 3);

        eventPublisher.publishDetected(event);

        verify(publisher).publishEvent(event);
    }

    @Test
    void publishStoredForwardsEventToApplicationEventPublisher() {
        KnowledgeGapStoredEvent event = new KnowledgeGapStoredEvent("gap-1", 1L);

        eventPublisher.publishStored(event);

        verify(publisher).publishEvent(event);
    }

    @Test
    void publishCompletedForwardsEventToApplicationEventPublisher() {
        KnowledgeGapCompletedEvent event = new KnowledgeGapCompletedEvent("gap-1", 1L);

        eventPublisher.publishCompleted(event);

        verify(publisher).publishEvent(event);
    }
}
