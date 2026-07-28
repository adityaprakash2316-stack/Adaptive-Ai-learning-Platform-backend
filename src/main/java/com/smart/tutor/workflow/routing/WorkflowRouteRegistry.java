package com.smart.tutor.workflow.routing;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class WorkflowRouteRegistry {

    private final List<WorkflowRoute> routes = new CopyOnWriteArrayList<>();

    public void register(WorkflowRoute route) {
        routes.add(route);
    }

    public List<WorkflowRoute> routesByPriorityDesc() {
        return routes.stream()
                .sorted(Comparator.comparingInt(WorkflowRoute::priority).reversed())
                .toList();
    }
}
