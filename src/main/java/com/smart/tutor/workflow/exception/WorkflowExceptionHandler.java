package com.smart.tutor.workflow.exception;

import com.smart.tutor.integration.correlation.CorrelationIdHolder;
import com.smart.tutor.integration.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.smart.tutor.workflow.controller")
public class WorkflowExceptionHandler {

    @ExceptionHandler(SchedulerException.class)
    public ResponseEntity<ErrorResponse> handleScheduler(SchedulerException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("SCHEDULER_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(TaskException.class)
    public ResponseEntity<ErrorResponse> handleTask(TaskException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("TASK_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(BatchException.class)
    public ResponseEntity<ErrorResponse> handleBatch(BatchException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("BATCH_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(MaintenanceException.class)
    public ResponseEntity<ErrorResponse> handleMaintenance(MaintenanceException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("MAINTENANCE_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(PipelineException.class)
    public ResponseEntity<ErrorResponse> handlePipeline(PipelineException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("PIPELINE_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(WorkflowExecutionException.class)
    public ResponseEntity<ErrorResponse> handleWorkflowExecution(WorkflowExecutionException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("WORKFLOW_EXECUTION_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(WorkflowException.class)
    public ResponseEntity<ErrorResponse> handleWorkflow(WorkflowException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("WORKFLOW_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }

    @ExceptionHandler(WorkflowBaseException.class)
    public ResponseEntity<ErrorResponse> handleWorkflowBase(WorkflowBaseException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("WORKFLOW_PLATFORM_ERROR", exception.getMessage(), CorrelationIdHolder.get()));
    }
}
