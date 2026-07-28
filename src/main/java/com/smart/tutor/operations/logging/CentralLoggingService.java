package com.smart.tutor.operations.logging;

import com.smart.tutor.operations.configuration.LoggingProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CentralLoggingService {

    private static final Logger LOG = LoggerFactory.getLogger("com.smart.tutor.operations");

    private final JsonLogFormatter jsonLogFormatter;
    private final LoggingProperties loggingProperties;

    public CentralLoggingService(JsonLogFormatter jsonLogFormatter, LoggingProperties loggingProperties) {
        this.jsonLogFormatter = jsonLogFormatter;
        this.loggingProperties = loggingProperties;
    }

    public void logInfo(String event, Map<String, Object> fields) {
        LOG.info(render(event, fields));
    }

    public void logWarn(String event, Map<String, Object> fields) {
        LOG.warn(render(event, fields));
    }

    public void logError(String event, Map<String, Object> fields, Throwable throwable) {
        LOG.error(render(event, fields), throwable);
    }

    private String render(String event, Map<String, Object> fields) {
        return loggingProperties.isJsonLoggingEnabled() ? jsonLogFormatter.format(event, fields) : event + " " + fields;
    }
}
