package com.smart.tutor.workflow.pipeline;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PipelineEngine {

    public <T> T run(List<PipelineStage<T>> stages, T input, PipelineContext pipelineContext) {
        T current = input;
        for (PipelineStage<T> stage : stages) {
            current = stage.process(current, pipelineContext);
        }
        return current;
    }
}
