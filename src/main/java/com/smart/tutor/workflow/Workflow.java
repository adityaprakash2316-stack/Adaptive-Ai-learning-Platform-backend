package com.smart.tutor.workflow;

public interface Workflow<INPUT, OUTPUT> {

    String name();

    OUTPUT execute(INPUT input, WorkflowContext workflowContext);
}
