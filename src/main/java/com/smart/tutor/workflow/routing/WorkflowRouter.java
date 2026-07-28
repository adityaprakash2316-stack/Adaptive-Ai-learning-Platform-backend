package com.smart.tutor.workflow.routing;

import com.smart.tutor.workflow.WorkflowContext;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class WorkflowRouter {

    private final WorkflowRouteRegistry routeRegistry;

    public WorkflowRouter(WorkflowRouteRegistry routeRegistry) {
        this.routeRegistry = routeRegistry;
    }

    public Optional<String> route(WorkflowContext context) {
        return routeRegistry.routesByPriorityDesc().stream()
                .filter(route -> route.matches(context))
                .map(WorkflowRoute::routeKey)
                .findFirst();
    }
}
