package com.smart.tutor.controller;

import com.smart.tutor.dto.StartSessionRequest;
import com.smart.tutor.dto.TutoringTurnRequest;
import com.smart.tutor.dto.TutoringTurnResponse;
import com.smart.tutor.service.TutoringService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tutoring")
@CrossOrigin(origins = "*") // tighten to the frontend origin in production
public class TutoringController {

    private final TutoringService tutoringService;

    public TutoringController(TutoringService tutoringService) {
        this.tutoringService = tutoringService;
    }

    @PostMapping("/session")
    public TutoringTurnResponse startSession(@Valid @RequestBody StartSessionRequest request) {
        return tutoringService.startSession(request.getStudentId(), request.getConceptId());
    }

    @PostMapping("/message")
    public TutoringTurnResponse respond(@Valid @RequestBody TutoringTurnRequest request) {
        return tutoringService.handleStudentTurn(request.getSessionId(), request.getMessage());
    }
}
