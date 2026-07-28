package com.smart.tutor.operations.profiling;

import com.smart.tutor.operations.performance.PerformanceCollector;
import com.smart.tutor.operations.performance.SlowExecutionDetector;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class MethodTimingAspect {

    private final PerformanceCollector performanceCollector;
    private final SlowExecutionDetector slowExecutionDetector;

    public MethodTimingAspect(PerformanceCollector performanceCollector, SlowExecutionDetector slowExecutionDetector) {
        this.performanceCollector = performanceCollector;
        this.slowExecutionDetector = slowExecutionDetector;
    }

    @Around("@annotation(profiledExecution)")
    public Object profile(ProceedingJoinPoint joinPoint, ProfiledExecution profiledExecution) throws Throwable {
        String operation = profiledExecution.value().isBlank()
                ? joinPoint.getSignature().toShortString()
                : profiledExecution.value();
        long startedAt = System.nanoTime();
        boolean success = true;
        try {
            return joinPoint.proceed();
        } catch (Throwable throwable) {
            success = false;
            throw throwable;
        } finally {
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            performanceCollector.record(profiledExecution.category(), operation, durationMs, success);
            slowExecutionDetector.inspect(profiledExecution.category(), operation, durationMs);
        }
    }
}
