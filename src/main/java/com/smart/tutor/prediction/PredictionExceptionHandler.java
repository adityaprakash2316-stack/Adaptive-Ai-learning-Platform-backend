package com.smart.tutor.prediction;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Error handling for {@link PredictionClient.PredictionClientException}, wherever it's thrown
 * from.
 *
 * This used to be scoped with {@code @RestControllerAdvice(basePackages =
 * "com.smart.tutor.prediction")}, on the assumption that only {@link PredictionController} (which
 * lives in that package) could ever let this exception escape. That assumption stopped being true
 * once {@code DecisionContextController} (package {@code com.smart.tutor.controller}) started
 * calling {@code PredictionService.predict()} directly to build a fresh {@code PredictionResponse}
 * before assembling a decision context. {@code basePackages} on a {@code @RestControllerAdvice}
 * scopes by the *handling controller's* package, not by where the exception type is defined or
 * thrown -- so a {@link PredictionClient.PredictionClientException} raised while
 * {@code DecisionContextController#build} was running (e.g. ml-engine rejecting a request with a
 * 400 for a missing feature) fell through this advice entirely and hit Spring's default error
 * handling instead: a bare 500 with no body (this project sets no
 * {@code server.error.include-message}, which defaults to {@code never}). That is exactly the
 * "500 Internal Server Error" symptom seen on {@code POST /api/v1/decision/context/build} --
 * this class was already handling the right exception, it just wasn't wired to catch it there.
 *
 * Handling by exception type rather than by caller package is the correct scope here: any
 * controller that (transitively) calls {@code PredictionService} should get the same translated
 * response, since the failure mode (ml-engine rejected the request, or ml-engine is unreachable)
 * doesn't depend on which endpoint happened to trigger it.
 *
 * This distinguishes the two cases using the exception's cause (populated by PredictionClient,
 * never discarded):
 * - ml-engine rejected the request outright (4xx, not retried) -> 502 Bad Gateway: our request to
 *   the upstream was malformed, not the caller's request to us.
 * - timeout, network failure, or 5xx surviving PredictionClient's retries -> 503 Service
 *   Unavailable: the upstream is temporarily unreachable/unhealthy, worth a client-side retry.
 */
@RestControllerAdvice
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