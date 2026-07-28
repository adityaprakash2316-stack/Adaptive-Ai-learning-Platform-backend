package com.smart.tutor.workflow.jobs;

import com.smart.tutor.workflow.events.WorkflowEventPublisher;
import com.smart.tutor.workflow.lifecycle.JobLifecycleState;
import com.smart.tutor.workflow.lifecycle.LifecycleTracker;
import com.smart.tutor.workflow.queue.BackgroundQueue;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class BackgroundJobRunner {

    private final BackgroundQueue backgroundQueue;
    private final LifecycleTracker lifecycleTracker;
    private final WorkflowEventPublisher workflowEventPublisher;

    public BackgroundJobRunner(BackgroundQueue backgroundQueue,
                                LifecycleTracker lifecycleTracker,
                                WorkflowEventPublisher workflowEventPublisher) {
        this.backgroundQueue = backgroundQueue;
        this.lifecycleTracker = lifecycleTracker;
        this.workflowEventPublisher = workflowEventPublisher;
    }

    public void submit(BackgroundJob backgroundJob) {
        backgroundQueue.enqueue(backgroundJob);
        lifecycleTracker.transition(backgroundJob.jobId(), JobLifecycleState.SCHEDULED);
    }

    @Async("workflowTaskExecutor")
    public void drainAndRun() {
        BackgroundJob job = backgroundQueue.poll();
        while (job != null) {
            runJob(job);
            job = backgroundQueue.poll();
        }
    }

    private void runJob(BackgroundJob job) {
        lifecycleTracker.transition(job.jobId(), JobLifecycleState.RUNNING);
        try {
            job.run();
            lifecycleTracker.transition(job.jobId(), JobLifecycleState.COMPLETED);
            workflowEventPublisher.publishLifecycleEvent(this, job.jobId(), JobLifecycleState.COMPLETED);
        } catch (Exception exception) {
            lifecycleTracker.transition(job.jobId(), JobLifecycleState.FAILED);
            workflowEventPublisher.publishLifecycleEvent(this, job.jobId(), JobLifecycleState.FAILED);
        }
    }
}
