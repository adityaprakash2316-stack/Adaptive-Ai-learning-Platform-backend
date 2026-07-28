package com.smart.tutor.achievement;

import com.smart.tutor.model.Achievement;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AchievementService {

    private final AchievementEngine engine;

    public AchievementService(AchievementEngine engine) {
        this.engine = engine;
    }

    public List<Achievement> list(Long studentId) {
        engine.evaluateAndAward(studentId);
        return engine.forStudent(studentId);
    }

    public List<Achievement> evaluateNow(Long studentId) {
        return engine.evaluateAndAward(studentId);
    }
}
