package com.smart.tutor.service;

import com.smart.tutor.model.TutoringSession;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class StreakCalculator {

    public int computeStreakDays(List<TutoringSession> sessions) {
        Set<LocalDate> activeDays = sessions.stream()
                .map(s -> s.getCreatedAt().toLocalDate())
                .collect(Collectors.toSet());
        int streak = 0;
        LocalDate day = LocalDate.now();
        while (activeDays.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }
}
