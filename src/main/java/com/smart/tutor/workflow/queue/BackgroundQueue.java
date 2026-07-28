package com.smart.tutor.workflow.queue;

import com.smart.tutor.workflow.jobs.BackgroundJob;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class BackgroundQueue {

    private final BlockingQueue<BackgroundJob> queue = new LinkedBlockingQueue<>();

    public void enqueue(BackgroundJob backgroundJob) {
        queue.offer(backgroundJob);
    }

    public BackgroundJob poll() {
        return queue.poll();
    }

    public int size() {
        return queue.size();
    }
}
