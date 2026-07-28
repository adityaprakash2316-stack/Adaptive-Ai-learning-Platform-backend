package com.smart.tutor.operations.profiling;

import com.smart.tutor.operations.performance.PerformanceCollector;
import com.smart.tutor.operations.performance.SlowExecutionDetector;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LayerTimingAspect {

    private final PerformanceCollector performanceCollector;
    private final SlowExecutionDetector slowExecutionDetector;

    public LayerTimingAspect(PerformanceCollector performanceCollector, SlowExecutionDetector slowExecutionDetector) {
        this.performanceCollector = performanceCollector;
        this.slowExecutionDetector = slowExecutionDetector;
    }

    @Around("@annotation(controllerTiming)")
    public Object profileController(ProceedingJoinPoint joinPoint, ControllerTiming controllerTiming) throws Throwable {
        return time("controller", label(joinPoint, controllerTiming.value()), joinPoint);
    }

    @Around("@annotation(serviceTiming)")
    public Object profileService(ProceedingJoinPoint joinPoint, ServiceTiming serviceTiming) throws Throwable {
        return time("service", label(joinPoint, serviceTiming.value()), joinPoint);
    }

    @Around("@annotation(repositoryTiming)")
    public Object profileRepository(ProceedingJoinPoint joinPoint, RepositoryTiming repositoryTiming) throws Throwable {
        return time("repository", label(joinPoint, repositoryTiming.value()), joinPoint);
    }

    private String label(ProceedingJoinPoint joinPoint, String configured) {
        return configured.isBlank() ? joinPoint.getSignature().toShortString() : configured;
    }

    private Object time(String category, String operation, ProceedingJoinPoint joinPoint) throws Throwable {
        long startedAt = System.nanoTime();
        boolean success = true;
        try {
            return joinPoint.proceed();
        } catch (Throwable throwable) {
            success = false;
            throw throwable;
        } finally {
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            performanceCollector.record(category, operation, durationMs, success);
            slowExecutionDetector.inspect(category, operation, durationMs);
        }
    }
}
