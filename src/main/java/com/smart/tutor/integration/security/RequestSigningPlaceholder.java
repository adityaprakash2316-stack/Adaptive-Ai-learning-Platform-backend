package com.smart.tutor.integration.security;

import org.springframework.http.HttpHeaders;

public interface RequestSigningPlaceholder {

    default HttpHeaders sign(HttpHeaders headers, byte[] body) {
        return headers;
    }
}
