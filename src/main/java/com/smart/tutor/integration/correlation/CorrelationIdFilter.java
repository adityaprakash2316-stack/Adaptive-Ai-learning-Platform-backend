package com.smart.tutor.integration.correlation;

import com.smart.tutor.integration.properties.IntegrationProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(1)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String MDC_KEY = "correlationId";

    private final IntegrationProperties integrationProperties;

    public CorrelationIdFilter(IntegrationProperties integrationProperties) {
        this.integrationProperties = integrationProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String headerName = integrationProperties.getDefaultCorrelationHeader();
        String correlationId = request.getHeader(headerName);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = CorrelationIdGenerator.generate();
        }
        try {
            CorrelationIdHolder.set(correlationId);
            MDC.put(MDC_KEY, correlationId);
            response.setHeader(headerName, correlationId);
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);
            CorrelationIdHolder.clear();
        }
    }
}
