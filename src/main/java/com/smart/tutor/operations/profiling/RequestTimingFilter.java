package com.smart.tutor.operations.profiling;

import com.smart.tutor.operations.metrics.EndpointMetricsCollector;
import com.smart.tutor.operations.performance.PerformanceCollector;
import com.smart.tutor.operations.performance.SlowExecutionDetector;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(3)
public class RequestTimingFilter extends OncePerRequestFilter {

    private final PerformanceCollector performanceCollector;
    private final SlowExecutionDetector slowExecutionDetector;
    private final EndpointMetricsCollector endpointMetricsCollector;

    public RequestTimingFilter(PerformanceCollector performanceCollector,
                                SlowExecutionDetector slowExecutionDetector,
                                EndpointMetricsCollector endpointMetricsCollector) {
        this.performanceCollector = performanceCollector;
        this.slowExecutionDetector = slowExecutionDetector;
        this.endpointMetricsCollector = endpointMetricsCollector;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        long startedAt = System.nanoTime();
        String uri = request.getRequestURI();
        boolean success = true;
        try {
            filterChain.doFilter(request, response);
            success = response.getStatus() < 500;
        } catch (ServletException | IOException | RuntimeException exception) {
            success = false;
            throw exception;
        } finally {
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            performanceCollector.record("request", uri, durationMs, success);
            slowExecutionDetector.inspect("request", uri, durationMs);
            endpointMetricsCollector.recordEndpointCall(uri, durationMs, response.getStatus());
        }
    }
}
