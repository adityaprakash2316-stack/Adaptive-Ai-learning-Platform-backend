package com.smart.tutor.prediction;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Scoped error handling for the prediction module only ({@code basePackages =
 * "com.smart.tutor.prediction"}), following the same per-module pattern as every other
 * {@code @RestControllerAdvice} in this codebase (see e.g. {@code FrontendGlobalExceptionHandler}).
 *
 * Before this existed, a {@link PredictionClient.PredictionClientException} -- thrown after
 * PredictionClient's own timeout+retry logic gives up, or immediately on a 4xx from ml-engine --
 * propagated uncaught out of {@link PredictionController}. Spring's default error handling then
 * returned a bare 500 with no message (this project sets no {@code server.error.include-message},
 * which defaults to {@code never}), giving the frontend's error-normalization layer
 * (api/errors/errorFactory.ts) nothing to show beyond a generic "request failed" -- and giving an
 * ml-engine-down outage the same HTTP status as an actual server bug.
 *
 * This distinguishes the two cases using the exception's cause (populated by PredictionClient,
 * never discarded):
 * - ml-engine rejected the request outright (4xx, not retried) -> 502 Bad Gateway: our request to
 *   the upstream was malformed, not the caller's request to us.
 * - timeout, network failure, or 5xx surviving PredictionClient's retries -> 503 Service
 *   Unavailable: the upstream is temporarily unreachable/unhealthy, worth a client-side retry.
 */
@RestControllerAdvice(basePackages = "com.smart.tutor.prediction")
public class PredictionExceptionHandler {

    @ExceptionHandler(PredictionClient.PredictionClientException.class)
    public ResponseEntity<PredictionErrorResponse> handlePredictionClientException(
            PredictionClient.PredictionClientException e) {
        if (e.getCause() instanceof WebClientResponseException wcre && wcre.getStatusCode().is4xxClientError()) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(PredictionErrorResponse.of("PREDICTION_REQUEST_REJECTED", e.getMessage()));
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(PredictionErrorResponse.of("PREDICTION_SERVICE_UNAVAILABLE", e.getMessage()));
    }
}
