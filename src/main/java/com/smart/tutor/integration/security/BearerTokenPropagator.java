package com.smart.tutor.integration.security;

import org.springframework.http.HttpHeaders;

public final class BearerTokenPropagator {

    private BearerTokenPropagator() {
    }

    public static void propagate(HttpHeaders headers, String token) {
        if (token != null && !token.isBlank()) {
            headers.add(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
    }
}
