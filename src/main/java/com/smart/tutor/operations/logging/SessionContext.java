package com.smart.tutor.operations.logging;

public record SessionContext(
        String sessionId,
        String userIdentifier,
        String clientChannel) {
}
