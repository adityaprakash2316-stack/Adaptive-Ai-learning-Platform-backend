package com.smart.tutor.integration.security;

import java.util.Optional;

public interface ApiKeyProvider {

    Optional<String> apiKey(String hostOrServiceId);
}
