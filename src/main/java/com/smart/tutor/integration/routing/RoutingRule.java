package com.smart.tutor.integration.routing;

public record RoutingRule(
        String pathPattern,
        String targetServiceId,
        int priority) {
}
