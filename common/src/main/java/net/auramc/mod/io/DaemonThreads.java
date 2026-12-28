package net.auramc.mod.io;

import java.util.concurrent.ThreadFactory;

public final class DaemonThreads {

    private DaemonThreads() {
    }

    public static ThreadFactory named(String name, int priority) {
        return task -> {
            Thread thread = new Thread(task, name);
            thread.setDaemon(true);
            thread.setPriority(priority);
            return thread;
        };
    }
}
