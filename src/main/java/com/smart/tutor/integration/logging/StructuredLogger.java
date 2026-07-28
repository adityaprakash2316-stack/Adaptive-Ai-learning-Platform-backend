package com.smart.tutor.integration.logging;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
public class StructuredLogger {

    private static final Logger LOG = LoggerFactory.getLogger("com.smart.tutor.integration");

    public void info(String event, Map<String, Object> fields) {
        LOG.info(render(event, fields));
    }

    public void warn(String event, Map<String, Object> fields) {
        LOG.warn(render(event, fields));
    }

    public void error(String event, Map<String, Object> fields, Throwable throwable) {
        LOG.error(render(event, fields), throwable);
    }

    private String render(String event, Map<String, Object> fields) {
        String correlationId = CorrelationIdHolder.get();
        String base = "event=" + event + " correlationId=" + correlationId;
        if (fields == null || fields.isEmpty()) {
            return base;
        }
        String rendered = fields.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(" "));
        return base + " " + rendered;
    }
}
