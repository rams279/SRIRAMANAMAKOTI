package com.atharva.rama.sriramakoti.capture;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Runs asynchronous jobs strictly one after another. Use from one thread only.
 */
final class SaveQueue<J> {

    interface Worker<J> {
        /** Must call {@code done} exactly once, when the job has finished. */
        void process(J job, Runnable done);
    }

    private final Queue<J> waiting = new ArrayDeque<>();
    private final Worker<J> worker;
    private boolean busy;
    private Runnable whenIdle;

    SaveQueue(Worker<J> worker) {
        this.worker = worker;
    }

    void add(J job) {
        waiting.add(job);
        if (!busy) {
            processNext();
        }
    }

    /** Runs the action once, after every job added so far has finished. */
    void whenIdle(Runnable action) {
        if (busy) {
            whenIdle = action;
        } else {
            action.run();
        }
    }

    private void processNext() {
        J job = waiting.poll();
        if (job != null) {
            busy = true;
            worker.process(job, this::processNext);
            return;
        }
        busy = false;
        if (whenIdle != null) {
            Runnable action = whenIdle;
            whenIdle = null;
            action.run();
        }
    }
}
