package com.smart.tutor.integration.security;

import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class NoOpApiKeyProvider implements ApiKeyProvider {

    @Override
    public Optional<String> apiKey(String hostOrServiceId) {
        return Optional.empty();
    }
}
