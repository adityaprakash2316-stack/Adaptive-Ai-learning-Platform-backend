package com.smart.tutor.controller;

import com.smart.tutor.dto.TimelineDTO;
import com.smart.tutor.service.timeline.TimelineService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Timeline Controller (Phase 2, Priority 3).
 *
 * No business logic here -- TimelineService already decides what counts
 * as a timeline-worthy milestone and builds the DTOs; this just exposes
 * it per student and per session.
 */
@RestController
@RequestMapping("/api/timeline")
@CrossOrigin(origins = "*")
public class TimelineController {

    private final TimelineService timelineService;

    public TimelineController(TimelineService timelineService) {
        this.timelineService = timelineService;
    }

    @GetMapping("/student/{studentId}")
    public List<TimelineDTO> forStudent(@PathVariable Long studentId) {
        return timelineService.forStudent(studentId);
    }

    @GetMapping("/session/{sessionId}")
    public List<TimelineDTO> forSession(@PathVariable Long sessionId) {
        return timelineService.forSession(sessionId);
    }
}
