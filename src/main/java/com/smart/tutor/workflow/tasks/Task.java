package com.smart.tutor.workflow.tasks;

public interface Task<INPUT, OUTPUT> {

    String name();

    OUTPUT run(INPUT input, TaskContext taskContext);
}
