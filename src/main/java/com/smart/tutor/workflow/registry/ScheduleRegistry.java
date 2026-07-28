package com.smart.tutor.workflow.registry;

import com.smart.tutor.workflow.metadata.ScheduleMetadata;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ScheduleRegistry {

    private final Map<String, ScheduleMetadata> schedules = new ConcurrentHashMap<>();

    public void register(ScheduleMetadata scheduleMetadata) {
        schedules.put(scheduleMetadata.scheduleId(), scheduleMetadata);
    }

    public void deregister(String scheduleId) {
        schedules.remove(scheduleId);
    }

    public Optional<ScheduleMetadata> find(String scheduleId) {
        return Optional.ofNullable(schedules.get(scheduleId));
    }

    public List<ScheduleMetadata> findAll() {
        return List.copyOf(schedules.values());
    }
}
