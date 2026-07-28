package com.smart.tutor.integration.resilience.fallback;

import java.util.function.Supplier;

public interface FallbackService {

    <T> T fallback(String operation, Supplier<T> defaultValueSupplier, Throwable throwable);
}
