package com.smart.tutor.frontend.common;

import java.time.LocalDateTime;

/**
 * Lightweight success acknowledgement for endpoints that confirm an action rather than return a
 * data payload (kept distinct from {@link ApiResponse} so controllers never have to invent a
 * placeholder body type just to say "this worked").
 */
public record SuccessResponse(boolean success, String message, LocalDateTime timestamp) {

    public static SuccessResponse of(String message) {
        return new SuccessResponse(true, message, LocalDateTime.now());
    }
}
