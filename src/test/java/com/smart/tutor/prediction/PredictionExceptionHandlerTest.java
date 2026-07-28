package com.smart.tutor.prediction;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class PredictionExceptionHandlerTest {

    private final PredictionExceptionHandler handler = new PredictionExceptionHandler();

    @Test
    void fourHundredClassCauseMapsToBadGateway() {
        WebClientResponseException badRequest = WebClientResponseException.create(
                400, "Bad Request", new HttpHeaders(), new byte[0], StandardCharsets.UTF_8);
        PredictionClient.PredictionClientException ex = new PredictionClient.PredictionClientException(
                "Prediction request rejected by ml-engine (400 BAD_REQUEST): invalid features", badRequest);

        ResponseEntity<PredictionErrorResponse> response = handler.handlePredictionClientException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
        assertThat(response.getBody().errorCode()).isEqualTo("PREDICTION_REQUEST_REJECTED");
    }

    @Test
    void timeoutOrNetworkFailureMapsToServiceUnavailable() {
        PredictionClient.PredictionClientException ex = new PredictionClient.PredictionClientException(
                "Prediction request failed: connection refused", new RuntimeException("connection refused"));

        ResponseEntity<PredictionErrorResponse> response = handler.handlePredictionClientException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody().errorCode()).isEqualTo("PREDICTION_SERVICE_UNAVAILABLE");
    }

    @Test
    void fiveHundredClassCauseAfterRetriesMapsToServiceUnavailable() {
        WebClientResponseException serverError = WebClientResponseException.create(
                503, "Service Unavailable", new HttpHeaders(), new byte[0], StandardCharsets.UTF_8);
        PredictionClient.PredictionClientException ex = new PredictionClient.PredictionClientException(
                "Prediction request failed (503 SERVICE_UNAVAILABLE) after retries: model loading", serverError);

        ResponseEntity<PredictionErrorResponse> response = handler.handlePredictionClientException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }
}
