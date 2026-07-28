package com.smart.tutor.workflow.executor;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.function.Supplier;

@Component
public class AsyncBarrier {

    private static final Duration DEFAULT_POLL_INTERVAL = Duration.ofMillis(50);

    private final AsyncExecutorService asyncExecutorService;
    private final AsyncRegistry asyncRegistry;

    public AsyncBarrier(AsyncExecutorService asyncExecutorService, AsyncRegistry asyncRegistry) {
        this.asyncExecutorService = asyncExecutorService;
        this.asyncRegistry = asyncRegistry;
    }

    public <T> ParallelExecutionResult<T> runAllAndAwait(String correlationId, List<Supplier<T>> operations, Duration timeout) {
        List<AsyncContext> contexts = operations.stream()
                .map(operation -> asyncExecutorService.submit(correlationId, operation))
                .toList();
        return await(contexts, timeout);
    }

    public <T> ParallelExecutionResult<T> await(List<AsyncContext> contexts, Duration timeout) {
        Instant deadline = Instant.now().plus(timeout);
        while (Instant.now().isBefore(deadline)) {
            if (allResolved(contexts)) {
                return ParallelExecutionResult.from(collectResults(contexts), false);
            }
            sleep(DEFAULT_POLL_INTERVAL);
        }
        return ParallelExecutionResult.from(collectResults(contexts), !allResolved(contexts));
    }

    private boolean allResolved(List<AsyncContext> contexts) {
        return contexts.stream()
                .allMatch(context -> asyncRegistry.find(context.operationId())
                        .map(AsyncResult::completed)
                        .orElse(false));
    }

    private List<AsyncResult<?>> collectResults(List<AsyncContext> contexts) {
        List<AsyncResult<?>> results = new java.util.ArrayList<>();
        for (AsyncContext context : contexts) {
            results.add(resultOrPending(context));
        }
        return results;
    }

    private AsyncResult<?> resultOrPending(AsyncContext context) {
        return asyncRegistry.find(context.operationId())
                .orElseGet(() -> AsyncResult.pending(context.operationId()));
    }

    private void sleep(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }
}
