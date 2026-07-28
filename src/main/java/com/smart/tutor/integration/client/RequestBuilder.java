package com.smart.tutor.integration.client;

import org.springframework.http.HttpHeaders;

import java.util.Map;

public final class RequestBuilder {

    private RequestBuilder() {
    }

    public static HttpHeaders buildHeaders(Map<String, String> headers) {
        HttpHeaders httpHeaders = new HttpHeaders();
        if (headers != null) {
            headers.forEach(httpHeaders::add);
        }
        return httpHeaders;
    }
}
