package com.smart.tutor.service;

import com.smart.tutor.model.TutoringMessage.Intent;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Rule-based intent classifier for student messages.
 * v1 implementation: weighted keyword/pattern scoring.
 * Upgrade path: replace scoreX() methods with a trained logistic regression
 * model while keeping the same public signature.
 */
@Service
public class MessageClassifierService {

    private static final List<String> SHORTCUT_PHRASES = List.of(
            "just tell me", "give me the answer", "what is the answer",
            "skip", "i don't want to think", "just give it to me",
            "can you just", "too hard just tell", "give up", "i give up"
    );

    private static final List<String> CONFUSION_PHRASES = List.of(
            "i don't understand", "i'm confused", "i dont get it",
            "what does that mean", "can you explain", "i'm stuck",
            "why", "how does", "i'm not sure", "not sure what"
    );

    private static final List<String> CHECKING_WORK_PHRASES = List.of(
            "is this right", "did i get it right", "is that correct",
            "am i right", "check my", "does this look right"
    );

    public Intent classify(String rawMessage, int previousShortcutAttempts) {
        String message = rawMessage.toLowerCase(Locale.ROOT).trim();

        double shortcutScore = scorePhrases(message, SHORTCUT_PHRASES) + shortLengthBonus(message);
        double confusionScore = scorePhrases(message, CONFUSION_PHRASES);
        double checkingScore = scorePhrases(message, CHECKING_WORK_PHRASES);

        // repeated shortcut-seeking escalates confidence, doesn't reset
        shortcutScore += previousShortcutAttempts * 0.15;

        if (shortcutScore >= confusionScore && shortcutScore >= checkingScore && shortcutScore > 0.3) {
            return Intent.SHORTCUT_SEEKING;
        }
        if (checkingScore >= confusionScore && checkingScore > 0.3) {
            return Intent.CHECKING_WORK;
        }
        if (confusionScore > 0.3) {
            return Intent.GENUINE_CONFUSION;
        }
        return Intent.ON_TRACK;
    }

    private double scorePhrases(String message, List<String> phrases) {
        double score = 0.0;
        for (String phrase : phrases) {
            if (message.contains(phrase)) {
                score += 0.5;
            }
        }
        return score;
    }

    // Very short messages ("idk", "?", "answer?") lean toward shortcut-seeking
    private double shortLengthBonus(String message) {
        int wordCount = message.isBlank() ? 0 : message.split("\\s+").length;
        if (wordCount <= 2) {
            return 0.25;
        }
        return 0.0;
    }
}
