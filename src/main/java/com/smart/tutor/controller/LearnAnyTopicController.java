package com.smart.tutor.controller;

import com.smart.tutor.dto.LearnAnyTopicRequest;
import com.smart.tutor.dto.TutoringTurnResponse;
import com.smart.tutor.service.LearnAnyTopicService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * Learning Planner Mode 1: "Learn Any Topic". Returns a TutoringTurnResponse
 * and hands off to the same TutoringController chat chain the AI Tutor page
 * already uses -- see LearnAnyTopicService's javadoc.
 */
@RestController
@RequestMapping("/api/learning-planner")
@CrossOrigin(origins = "*")
public class LearnAnyTopicController {

    private final LearnAnyTopicService learnAnyTopicService;

    public LearnAnyTopicController(LearnAnyTopicService learnAnyTopicService) {
        this.learnAnyTopicService = learnAnyTopicService;
    }

    @PostMapping("/learn-any-topic")
    public TutoringTurnResponse learnAnyTopic(@Valid @RequestBody LearnAnyTopicRequest request) {
        return learnAnyTopicService.learn(request.getStudentId(), request.getTopicName());
    }
}