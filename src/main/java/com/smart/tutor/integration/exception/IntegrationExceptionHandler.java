package com.smart.tutor.integration.exception;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import com.smart.tutor.integration.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.smart.tutor.integration.gateway.controller")
public class IntegrationExceptionHandler {

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleServiceUnavailable(ServiceUnavailableException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ErrorResponse.of("SERVICE_UNAVAILABLE", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity<ErrorResponse> handleTimeout(TimeoutException exception) {
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                .body(ErrorResponse.of("TIMEOUT", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(ClientException.class)
    public ResponseEntity<ErrorResponse> handleClient(ClientException exception) {
        HttpStatus status = HttpStatus.resolve(exception.getStatusCode());
        status = status == null ? HttpStatus.BAD_GATEWAY : status;
        return ResponseEntity.status(status)
                .body(ErrorResponse.of("CLIENT_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(GatewayException.class)
    public ResponseEntity<ErrorResponse> handleGateway(GatewayException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(ErrorResponse.of("GATEWAY_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(CommunicationException.class)
    public ResponseEntity<ErrorResponse> handleCommunication(CommunicationException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(ErrorResponse.of("COMMUNICATION_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(IntegrationException.class)
    public ResponseEntity<ErrorResponse> handleIntegration(IntegrationException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("INTEGRATION_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }
}
