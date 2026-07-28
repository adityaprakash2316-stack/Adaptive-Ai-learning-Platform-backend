package com.smart.tutor.operations.logging;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Component
public class LogContextManager {

    private static final String SESSION_MDC_KEY = "sessionId";

    public void bindSession(SessionContext sessionContext) {
        if (sessionContext != null && sessionContext.sessionId() != null) {
            MDC.put(SESSION_MDC_KEY, sessionContext.sessionId());
        }
    }

    public void clearSession() {
        MDC.remove(SESSION_MDC_KEY);
    }

    public String currentCorrelationId() {
        return CorrelationIdHolder.getOrGenerate();
    }

    public String currentRequestId() {
        return RequestIdHolder.getOrGenerate();
    }
}
