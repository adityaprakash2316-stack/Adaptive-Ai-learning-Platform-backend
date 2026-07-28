package com.smart.tutor.workflow.routing;

import com.smart.tutor.workflow.WorkflowContext;

import java.util.function.Predicate;

public record WorkflowRoute(String routeKey, int priority, Predicate<WorkflowContext> matcher) {

    public WorkflowRoute {
        if (routeKey == null || routeKey.isBlank()) {
            throw new IllegalArgumentException("routeKey must not be blank");
        }
        if (matcher == null) {
            throw new IllegalArgumentException("matcher must not be null");
        }
    }

    public boolean matches(WorkflowContext context) {
        return matcher.test(context);
    }
}
