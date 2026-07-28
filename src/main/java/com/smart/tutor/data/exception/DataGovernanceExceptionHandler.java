package com.smart.tutor.data.exception;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import com.smart.tutor.integration.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.smart.tutor.data.controller")
public class DataGovernanceExceptionHandler {

    @ExceptionHandler(DatasetException.class)
    public ResponseEntity<ErrorResponse> handleDataset(DatasetException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("DATASET_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(FeatureMetadataException.class)
    public ResponseEntity<ErrorResponse> handleFeatureMetadata(FeatureMetadataException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("FEATURE_METADATA_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(RegistryException.class)
    public ResponseEntity<ErrorResponse> handleRegistry(RegistryException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of("REGISTRY_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(GovernanceException.class)
    public ResponseEntity<ErrorResponse> handleGovernance(GovernanceException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of("GOVERNANCE_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(DataValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(DataValidationException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("DATA_VALIDATION_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(LineageException.class)
    public ResponseEntity<ErrorResponse> handleLineage(LineageException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("LINEAGE_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(ApprovalException.class)
    public ResponseEntity<ErrorResponse> handleApproval(ApprovalException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of("APPROVAL_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(DataGovernanceException.class)
    public ResponseEntity<ErrorResponse> handleGeneric(DataGovernanceException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("DATA_GOVERNANCE_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }
}
