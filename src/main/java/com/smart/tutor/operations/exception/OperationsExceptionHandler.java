package com.smart.tutor.operations.exception;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import com.smart.tutor.integration.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.smart.tutor.operations.controller")
public class OperationsExceptionHandler {

    @ExceptionHandler(HealthException.class)
    public ResponseEntity<ErrorResponse> handleHealth(HealthException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ErrorResponse.of("HEALTH_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(MetricException.class)
    public ResponseEntity<ErrorResponse> handleMetric(MetricException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("METRIC_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(TracingException.class)
    public ResponseEntity<ErrorResponse> handleTracing(TracingException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("TRACING_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(AuditException.class)
    public ResponseEntity<ErrorResponse> handleAudit(AuditException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("AUDIT_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(PerformanceException.class)
    public ResponseEntity<ErrorResponse> handlePerformance(PerformanceException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("PERFORMANCE_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(AlertException.class)
    public ResponseEntity<ErrorResponse> handleAlert(AlertException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("ALERT_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(DiagnosticException.class)
    public ResponseEntity<ErrorResponse> handleDiagnostic(DiagnosticException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("DIAGNOSTIC_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(MonitoringException.class)
    public ResponseEntity<ErrorResponse> handleMonitoring(MonitoringException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("MONITORING_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(OperationsException.class)
    public ResponseEntity<ErrorResponse> handleOperations(OperationsException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("OPERATIONS_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }
}
