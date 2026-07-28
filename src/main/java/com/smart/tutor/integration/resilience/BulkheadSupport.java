package com.smart.tutor.integration.resilience;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class BulkheadSupport {

    private final BulkheadRegistry bulkheadRegistry;

    public BulkheadSupport(BulkheadRegistry bulkheadRegistry) {
        this.bulkheadRegistry = bulkheadRegistry;
    }

    public <T> T executeIsolated(String operationName, Supplier<T> supplier) {
        Bulkhead bulkhead = bulkheadRegistry.bulkhead(operationName, BulkheadConfig.ofDefaults());
        return Bulkhead.decorateSupplier(bulkhead, supplier).get();
    }
}
