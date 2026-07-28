package com.smart.tutor.interaction;

import java.util.Objects;

/**
 * Student Answer (Chapter 10D -- Student Interaction Engine).
 *
 * <p>Chapter brief CREATE PACKAGE item 25 -- the smallest unit of "what the student actually
 * submitted": {@link #text()} (raw, unparsed student input; blank when {@link #skipped()} is
 * {@code true}), {@link #skipped()} (the student explicitly skipped the question, distinct from
 * an empty-but-attempted answer), and {@link #selfReportedConfidence()} (an optional student-
 * supplied "how sure are you?" value in {@code [0.0, 1.0]}, {@code null} when not collected).
 *
 * <p>Deliberately holds no grading outcome, no expected answer, and no timing -- those are
 * {@link StudentResponse}'s job (the envelope one answer arrives in) and {@link
 * InteractionAnalyzer}'s job (the grading itself). This split mirrors the chapter brief's own
 * distinction between "Student Response" (item 23) and "Student Answer" (item 25): a response is
 * the full submission event; an answer is the content of what was submitted. Nothing in this
 * package ever compares one {@code StudentAnswer} to another directly -- {@link
 * InteractionAnalyzer#analyze(InteractionContext)} does that once, against {@link
 * InteractionContext#expectedAnswer()}, after {@link StudentResponse} has already been flattened
 * onto {@link InteractionContext} by {@link InteractionContext#from}.
 */
public record StudentAnswer(String text, boolean skipped, Double selfReportedConfidence) {

    public StudentAnswer {
        Objects.requireNonNull(text, "text");
        if (selfReportedConfidence != null && (selfReportedConfidence < 0.0 || selfReportedConfidence > 1.0)) {
            throw new IllegalArgumentException(
                    "selfReportedConfidence must be within [0.0, 1.0], got " + selfReportedConfidence);
        }
        if (skipped && !text.isBlank()) {
            throw new IllegalArgumentException("a skipped answer must carry blank text, got \"" + text + "\"");
        }
    }

    /** An answer the student actually typed or otherwise supplied, with an optional
     * self-reported confidence. */
    public static StudentAnswer of(String text, Double selfReportedConfidence) {
        return new StudentAnswer(text == null ? "" : text, false, selfReportedConfidence);
    }

    /** The answer for a question the student explicitly skipped -- always blank text, and
     * {@code selfReportedConfidence} is {@code null} since no confidence was ever expressed.
     * Named distinctly from the record's own {@link #skipped()} accessor to avoid a name clash
     * (a static factory can't share a name with an instance accessor of a different return
     * type). */
    public static StudentAnswer skippedAnswer() {
        return new StudentAnswer("", true, null);
    }
}
