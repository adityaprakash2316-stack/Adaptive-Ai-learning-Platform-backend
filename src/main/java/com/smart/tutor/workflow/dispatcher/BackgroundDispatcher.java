package com.smart.tutor.workflow.dispatcher;

import com.smart.tutor.workflow.jobs.BackgroundJob;
import com.smart.tutor.workflow.jobs.BackgroundJobRunner;
import org.springframework.stereotype.Component;

@Component
public class BackgroundDispatcher {

    private final BackgroundJobRunner backgroundJobRunner;

    public BackgroundDispatcher(BackgroundJobRunner backgroundJobRunner) {
        this.backgroundJobRunner = backgroundJobRunner;
    }

    public void dispatch(BackgroundJob backgroundJob) {
        backgroundJobRunner.submit(backgroundJob);
        backgroundJobRunner.drainAndRun();
    }
}
