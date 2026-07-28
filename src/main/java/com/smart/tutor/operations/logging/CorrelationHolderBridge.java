package com.smart.tutor.operations.logging;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;

final class CorrelationHolderBridge {

    private CorrelationHolderBridge() {
    }

    static String correlationId() {
        return CorrelationIdHolder.getOrGenerate();
    }
}
