package com.smart.tutor.workflow.registry;

import com.smart.tutor.workflow.tasks.Task;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TaskRegistry {

    private final Map<String, Task<?, ?>> tasks = new ConcurrentHashMap<>();

    public void register(String taskName, Task<?, ?> task) {
        tasks.put(taskName, task);
    }

    public Optional<Task<?, ?>> find(String taskName) {
        return Optional.ofNullable(tasks.get(taskName));
    }

    public Map<String, Task<?, ?>> allTasks() {
        return Map.copyOf(tasks);
    }
}
