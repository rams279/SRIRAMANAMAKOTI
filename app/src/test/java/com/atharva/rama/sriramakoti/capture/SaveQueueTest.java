package com.atharva.rama.sriramakoti.capture;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SaveQueueTest {

    private final List<String> log = new ArrayList<>();
    private Runnable finishCurrent;
    private final SaveQueue<String> queue = new SaveQueue<>((job, done) -> {
        log.add(job);
        finishCurrent = done;
    });

    @Test
    public void jobsRunOneAfterAnother() {
        queue.add("first");
        queue.add("second");
        assertEquals(Arrays.asList("first"), log);
        finishCurrent.run();
        assertEquals(Arrays.asList("first", "second"), log);
    }

    @Test
    public void whenIdleWaitsForEveryQueuedJob() {
        queue.add("first");
        queue.add("second");
        queue.whenIdle(() -> log.add("closed"));
        finishCurrent.run();
        finishCurrent.run();
        assertEquals(Arrays.asList("first", "second", "closed"), log);
    }

    @Test
    public void whenIdleRunsAtOnceWithoutJobs() {
        queue.whenIdle(() -> log.add("closed"));
        assertEquals(Arrays.asList("closed"), log);
    }

    @Test
    public void acceptsJobsAgainAfterBeingIdle() {
        queue.add("first");
        finishCurrent.run();
        queue.add("second");
        assertEquals(Arrays.asList("first", "second"), log);
    }
}
