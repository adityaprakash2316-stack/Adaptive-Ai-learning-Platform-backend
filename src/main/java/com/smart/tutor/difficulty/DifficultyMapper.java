package com.smart.tutor.difficulty;

import com.smart.tutor.difficulty.dto.DifficultyDTO;
import org.springframework.stereotype.Component;

@Component
public class DifficultyMapper {

    public DifficultyDTO toDto(DifficultyProfile profile) {
        return new DifficultyDTO(
                profile.difficultyId(),
                profile.studentId(),
                profile.recommendedDifficulty(),
                profile.challengeScore().value(),
                profile.challengeScore().band(),
                profile.confidence().value(),
                profile.confidence().band(),
                profile.explanation(),
                profile.supportingFactors(),
                profile.adaptationSummary().headline(),
                profile.adaptationSummary().highlights(),
                profile.timestamp());
    }
}
