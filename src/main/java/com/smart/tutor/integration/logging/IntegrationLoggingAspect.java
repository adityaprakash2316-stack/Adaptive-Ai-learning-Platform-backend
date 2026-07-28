package com.smart.tutor.integration.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class IntegrationLoggingAspect {

    private final ExecutionLogger executionLogger;

    public IntegrationLoggingAspect(ExecutionLogger executionLogger) {
        this.executionLogger = executionLogger;
    }

    @Around("@annotation(traced)")
    public Object logExecution(ProceedingJoinPoint joinPoint, Traced traced) throws Throwable {
        String operation = traced.value().isBlank() ? joinPoint.getSignature().toShortString() : traced.value();
        long startedAt = System.nanoTime();
        executionLogger.logStart(operation);
        try {
            Object result = joinPoint.proceed();
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            executionLogger.logEnd(operation, durationMs, true);
            return result;
        } catch (Throwable throwable) {
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            executionLogger.logFailure(operation, durationMs, throwable);
            throw throwable;
        }
    }
}
