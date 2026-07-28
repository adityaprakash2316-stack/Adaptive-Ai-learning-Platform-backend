package com.smart.tutor.workflow.batch;

import java.util.List;

public interface BatchJob<T> {

    String name();

    void processItem(T item, BatchContext batchContext);

    default void processChunk(List<T> chunk, BatchContext batchContext) {
        chunk.forEach(item -> processItem(item, batchContext));
    }
}
