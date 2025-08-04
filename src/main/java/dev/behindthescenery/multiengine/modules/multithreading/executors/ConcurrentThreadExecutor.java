package dev.behindthescenery.multiengine.modules.multithreading.executors;

import java.util.concurrent.LinkedBlockingQueue;

public class ConcurrentThreadExecutor extends BaseThreadExecutor{

    public ConcurrentThreadExecutor(String executorName, int threadsCount) {
        super(executorName, Worker::new, new LinkedBlockingQueue<>(), threadsCount);
    }
}
