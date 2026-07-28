package com.smart.tutor.pipeline.exception;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import com.smart.tutor.integration.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.smart.tutor.pipeline.controller")
public class PipelineControllerExceptionHandler {

    @ExceptionHandler(PipelineValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(PipelineValidationException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("PIPELINE_VALIDATION_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(PipelineConfigurationException.class)
    public ResponseEntity<ErrorResponse> handleConfiguration(PipelineConfigurationException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("PIPELINE_CONFIGURATION_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(PipelineRegistryException.class)
    public ResponseEntity<ErrorResponse> handleRegistry(PipelineRegistryException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of("PIPELINE_REGISTRY_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(PipelineLifecycleException.class)
    public ResponseEntity<ErrorResponse> handleLifecycle(PipelineLifecycleException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of("PIPELINE_LIFECYCLE_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(PipelineIntegrationException.class)
    public ResponseEntity<ErrorResponse> handleIntegration(PipelineIntegrationException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(ErrorResponse.of("PIPELINE_INTEGRATION_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(PipelineExecutionException.class)
    public ResponseEntity<ErrorResponse> handleExecution(PipelineExecutionException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("PIPELINE_EXECUTION_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(AiPipelineException.class)
    public ResponseEntity<ErrorResponse> handleGeneric(AiPipelineException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("PIPELINE_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }
}
