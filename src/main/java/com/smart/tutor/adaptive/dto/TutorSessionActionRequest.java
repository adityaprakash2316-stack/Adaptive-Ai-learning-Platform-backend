package com.smart.tutor.adaptive.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

/**
 * Tutor Session Action Request (Chapter 10A -- Adaptive Tutor Core).
 *
 * <p>Wire shape for the body of {@code POST /api/v1/tutor/pause}, {@code
 * POST /api/v1/tutor/resume}, and {@code POST /api/v1/tutor/end} -- all three of {@code
 * TutorController}'s state-changing endpoints besides {@code /start} act on an existing {@link
 * TutorSession} and need nothing beyond its ID to do so, since every other field {@code
 * AdaptiveTutorService#pause}/{@code resume}/{@code end} needs already lives on the stored
 * session itself (see {@code TutorSessionManager#require}). One shared record covers all three
 * request bodies rather than three near-identical single-field records, the same economy {@code
 * TutorStartRequest}'s javadoc contrasts against.
 */
public record TutorSessionActionRequest(@NotBlank String tutorSessionId) {

    public TutorSessionActionRequest {
        Objects.requireNonNull(tutorSessionId, "tutorSessionId");
    }
}
