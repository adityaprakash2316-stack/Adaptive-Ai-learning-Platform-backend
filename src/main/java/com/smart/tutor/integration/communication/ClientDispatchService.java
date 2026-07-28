package com.smart.tutor.integration.communication;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import com.smart.tutor.integration.dto.ClientResponse;
import com.smart.tutor.integration.dto.IntegrationRequest;
import com.smart.tutor.integration.dto.IntegrationResponse;
import com.smart.tutor.integration.event.EventMetadata;
import com.smart.tutor.integration.event.ServiceCallCompletedEvent;
import com.smart.tutor.integration.event.publisher.IntegrationEventPublisher;
import com.smart.tutor.integration.metrics.SlowRequestDetector;
import com.smart.tutor.integration.resilience.ResilienceExecutor;
import com.smart.tutor.integration.routing.RequestDispatcher;
import com.smart.tutor.integration.routing.ResponseDispatcher;
import org.springframework.stereotype.Component;

@Component
public class ClientDispatchService {

    private final RequestDispatcher requestDispatcher;
    private final ResponseDispatcher responseDispatcher;
    private final ResilienceExecutor resilienceExecutor;
    private final IntegrationEventPublisher integrationEventPublisher;
    private final SlowRequestDetector slowRequestDetector;

    public ClientDispatchService(RequestDispatcher requestDispatcher,
                                  ResponseDispatcher responseDispatcher,
                                  ResilienceExecutor resilienceExecutor,
                                  IntegrationEventPublisher integrationEventPublisher,
                                  SlowRequestDetector slowRequestDetector) {
        this.requestDispatcher = requestDispatcher;
        this.responseDispatcher = responseDispatcher;
        this.resilienceExecutor = resilienceExecutor;
        this.integrationEventPublisher = integrationEventPublisher;
        this.slowRequestDetector = slowRequestDetector;
    }

    public IntegrationResponse<String> dispatch(IntegrationRequest integrationRequest) {
        String correlationId = integrationRequest.correlationId() != null
                ? integrationRequest.correlationId()
                : CorrelationIdHolder.getOrGenerate();
        long startedAt = System.nanoTime();

        ClientResponse clientResponse = resilienceExecutor.execute(
                integrationRequest.targetServiceId(),
                () -> requestDispatcher.dispatch(integrationRequest),
                null);

        long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
        slowRequestDetector.inspect(integrationRequest.targetServiceId(), durationMs);

        integrationEventPublisher.publish(new ServiceCallCompletedEvent(
                EventMetadata.of("ServiceCallCompleted", correlationId),
                integrationRequest.targetServiceId(),
                clientResponse.isSuccessful(),
                durationMs));

        return responseDispatcher.toIntegrationResponse(clientResponse, correlationId);
    }
}
