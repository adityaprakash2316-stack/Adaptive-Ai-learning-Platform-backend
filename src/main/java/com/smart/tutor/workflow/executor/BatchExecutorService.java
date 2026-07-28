package com.smart.tutor.workflow.executor;

import com.smart.tutor.workflow.batch.BatchContext;
import com.smart.tutor.workflow.batch.BatchJob;
import com.smart.tutor.workflow.batch.BatchResult;
import com.smart.tutor.workflow.configuration.BatchProperties;
import com.smart.tutor.workflow.events.WorkflowEventPublisher;
import com.smart.tutor.workflow.exception.BatchException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class BatchExecutorService {

    private final BatchProperties batchProperties;
    private final WorkflowEventPublisher workflowEventPublisher;

    public BatchExecutorService(BatchProperties batchProperties, WorkflowEventPublisher workflowEventPublisher) {
        this.batchProperties = batchProperties;
        this.workflowEventPublisher = workflowEventPublisher;
    }

    public <T> BatchResult execute(BatchJob<T> batchJob, List<T> items) {
        String batchId = UUID.randomUUID().toString();
        BatchContext batchContext = new BatchContext(batchId, batchProperties.getChunkSize());
        workflowEventPublisher.publishBatchEvent(this, batchId, "STARTED");
        int processed = 0;
        int failed = 0;
        for (int i = 0; i < items.size(); i += batchContext.chunkSize()) {
            List<T> chunk = items.subList(i, Math.min(i + batchContext.chunkSize(), items.size()));
            try {
                batchJob.processChunk(chunk, batchContext);
                processed += chunk.size();
            } catch (Exception exception) {
                failed += chunk.size();
                if (!batchProperties.isContinueOnItemFailure()) {
                    workflowEventPublisher.publishBatchEvent(this, batchId, "FAILED");
                    throw new BatchException("Batch execution failed: " + batchJob.name(), exception);
                }
            }
        }
        workflowEventPublisher.publishBatchEvent(this, batchId, "COMPLETED");
        return new BatchResult(batchId, processed, failed, Instant.now());
    }
}
