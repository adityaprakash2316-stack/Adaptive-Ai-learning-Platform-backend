package com.smart.tutor.controller;

import com.smart.tutor.dto.ReviewDueDTO;
import com.smart.tutor.dto.TutoringTurnResponse;
import com.smart.tutor.service.SpacedRepetitionService;
import com.smart.tutor.service.TutoringService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/spaced-repetition")
@CrossOrigin(origins = "*")
public class SpacedRepetitionController {

    private final SpacedRepetitionService spacedRepetitionService;
    private final TutoringService tutoringService;

    public SpacedRepetitionController(SpacedRepetitionService spacedRepetitionService, TutoringService tutoringService) {
        this.spacedRepetitionService = spacedRepetitionService;
        this.tutoringService = tutoringService;
    }

    @GetMapping("/{studentId}/due")
    public List<ReviewDueDTO> dueForReview(@PathVariable Long studentId) {
        return spacedRepetitionService.dueForReview(studentId);
    }

    /** Starts an ordinary TutoringSession on a due concept -- same startSession TutoringController#session uses. */
    @PostMapping("/{studentId}/review/{conceptId}")
    public TutoringTurnResponse startReview(@PathVariable Long studentId, @PathVariable Long conceptId) {
        return tutoringService.startSession(studentId, conceptId);
    }
}