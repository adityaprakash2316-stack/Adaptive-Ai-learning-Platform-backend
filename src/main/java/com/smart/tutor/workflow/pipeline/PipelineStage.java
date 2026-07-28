package com.smart.tutor.workflow.pipeline;

public interface PipelineStage<T> {

    String name();

    T process(T input, PipelineContext pipelineContext);
}
