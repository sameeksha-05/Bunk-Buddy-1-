package com.attend.alert;

import com.attend.subject.CourseComponent;
import java.util.LinkedList;
import java.util.Queue;

// Shared object between the two threads
public class AlertBoard {
    private final Queue<CourseComponent> updates = new LinkedList<>();
    private boolean closed = false;

    public synchronized void post(CourseComponent course) {
        updates.add(course);
        notifyAll();
    }

    public synchronized void close() {
        closed = true;
        notifyAll();
    }

    // Waits for an update; returns null when there is no more work
    public synchronized CourseComponent take() throws InterruptedException {
        while (updates.isEmpty() && !closed) {
            wait();
        }
        return updates.poll();
    }
}
