package com.smart.tutor.controller;

import com.smart.tutor.achievement.AchievementService;
import com.smart.tutor.model.Achievement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/achievements")
public class AchievementController {

    private final AchievementService service;

    public AchievementController(AchievementService service) {
        this.service = service;
    }

    @GetMapping("/{studentId}")
    public List<Achievement> list(@PathVariable Long studentId) {
        return service.list(studentId);
    }

    @PostMapping("/{studentId}/evaluate")
    public List<Achievement> evaluateNow(@PathVariable Long studentId) {
        return service.evaluateNow(studentId);
    }
}
