package com.smart.tutor.service;

import com.smart.tutor.dto.CheatingSignal;
import com.smart.tutor.model.TutoringMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Goes beyond MessageClassifierService's single-message intent classification:
 * looks at PATTERNS across the whole session history. Wired into
 * TutoringService.handleActiveTurn -- when suspicious, the backend forces
 * an extra reasoning question instead of advancing the hint level or
 * accepting the answer at face value, regardless of what the LLM proposes.
 */
@Service
public class CheatingDetectorService {

    private static final int REPEATED_SHORTCUT_THRESHOLD = 3;
    private static final int REASONING_WORD_FLOOR = 6; // "perfect" answers with fewer words than this + no hint used are suspicious

    public CheatingSignal analyze(List<TutoringMessage> sessionHistory, String latestStudentMessage, int currentHintLevel) {
        List<String> reasons = new ArrayList<>();

        long shortcutCount = sessionHistory.stream()
                .filter(m -> m.getRole() == TutoringMessage.Role.STUDENT)
                .filter(m -> m.getIntent() == TutoringMessage.Intent.SHORTCUT_SEEKING)
                .count();
        if (shortcutCount >= REPEATED_SHORTCUT_THRESHOLD) {
            reasons.add("Repeated shortcut-seeking (" + shortcutCount + " times this session)");
        }

        if (isDuplicateOfPriorMessage(sessionHistory, latestStudentMessage)) {
            reasons.add("Message is a copy/repeat of an earlier message in this session");
        }

        if (looksLikePerfectAnswerWithoutReasoning(latestStudentMessage, currentHintLevel)) {
            reasons.add("Answer looks complete/correct with no visible reasoning, at hint level " + currentHintLevel);
        }

        return new CheatingSignal(!reasons.isEmpty(), reasons);
    }

    private boolean isDuplicateOfPriorMessage(List<TutoringMessage> history, String latest) {
        String normalized = normalize(latest);
        if (normalized.isBlank()) return false;
        return history.stream()
                .filter(m -> m.getRole() == TutoringMessage.Role.STUDENT)
                .map(m -> normalize(m.getMessage()))
                .filter(text -> !text.isBlank())
                .anyMatch(text -> text.equals(normalized));
    }

    private boolean looksLikePerfectAnswerWithoutReasoning(String message, int hintLevel) {
        if (message == null) return false;
        int wordCount = message.trim().isEmpty() ? 0 : message.trim().split("\\s+").length;
        boolean hasReasoningMarkers = message.toLowerCase(Locale.ROOT).matches(".*(because|since|therefore|so that|due to).*");
        // At hint level 0 (no help given yet) a very short, confident answer with
        // no reasoning language is a mild signal worth a closer look.
        return hintLevel == 0 && wordCount > 0 && wordCount < REASONING_WORD_FLOOR && !hasReasoningMarkers;
    }

    private String normalize(String text) {
        return text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
    }
}
