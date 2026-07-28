package com.smart.tutor.data.lineage;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class DependencyGraph {

    private final Map<String, Set<String>> edges = new ConcurrentHashMap<>();

    public void addDependency(String fromNode, String toNode) {
        edges.computeIfAbsent(fromNode, key -> new CopyOnWriteArraySet<>()).add(toNode);
    }

    public Set<String> dependenciesOf(String node) {
        return Set.copyOf(edges.getOrDefault(node, Set.of()));
    }
}
