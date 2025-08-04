package dev.behindthescenery.multiengine.modules.multithreading.executors;

import com.mfk.lockfree.queue.LockFreeQueue;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Function;
import java.util.function.Supplier;

public class LockFreeThreadExecutor implements ExecutorService {
    private final LockFreeQueue<Runnable> executableTasks;
    private final Thread[] workerThreads;
    private final AtomicBoolean isShutdown;

    private LockFreeThreadExecutor(String executorName, Function<LockFreeThreadExecutor, Worker> workerSupplier, int threadsCount) {
        this.executableTasks = LockFreeQueue.newQueue();
        this.workerThreads = new Thread[threadsCount];
        this.isShutdown = new AtomicBoolean(false);

        StringBuilder nameBuilder = new StringBuilder(executorName).append(": ");
        for (int i = 0; i < threadsCount; i++) {
            workerThreads[i] = new Thread(workerSupplier.apply(this), nameBuilder.toString() + i);
            workerThreads[i].start();
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public void execute(Runnable command) {
        if (isShutdown.get()) {
            throw new IllegalStateException("Executor is shut down");
        }
        executableTasks.add(createTask(command));
    }

    public <T> CompletableFuture<T> submit(Supplier<T> supplier) {
        BExecutorTask<T> task = createTask(supplier);
        execute(task);
        return task.getFuture();
    }

    private <T> BExecutorTask<T> createTask(Supplier<T> supplier) {
        return new BExecutorTask<>(supplier);
    }

    private BExecutorTask<Void> createTask(Runnable runnable) {
        return BExecutorTask.createVoid(runnable);
    }

    @Override
    public void shutdown() {
        if (stopThreads()) {
            isShutdown.set(true);
        }
    }

    @Override
    public List<Runnable> shutdownNow() {
        shutdown();
        return List.of();
    }

    @Override
    public boolean isShutdown() {
        return isShutdown.get();
    }

    @Override
    public boolean isTerminated() {
        return isShutdown.get() && Arrays.stream(workerThreads).noneMatch(Thread::isAlive);
    }

    @Override
    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        for (Thread threadWorker : workerThreads) {
            long remaining = deadline - System.nanoTime();
            if (remaining <= 0) {
                return false;
            }
            threadWorker.join(TimeUnit.NANOSECONDS.toMillis(remaining));
        }
        return isTerminated();
    }

    protected boolean stopThreads() {
        if (!isShutdown.get()) {
            for (Thread threadWorker : workerThreads) {
                if (!threadWorker.isInterrupted()) {
                    try {
                        threadWorker.interrupt();
                        threadWorker.join(5000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return false;
                    }
                }
            }
            return true;
        }
        return false;
    }

    public LockFreeThreadExecutor shutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
        return this;
    }

    public static class Worker implements Runnable {
        private final LockFreeThreadExecutor executor;

        public Worker(LockFreeThreadExecutor executor) {
            this.executor = executor;
        }

        @Override
        public void run() {
            while (!Thread.currentThread().isInterrupted() && !executor.isShutdown.get()) {
                Optional<Runnable> task = Optional.empty();
                try {
                    task = executor.executableTasks.poll();
                    if (task.isEmpty()) {
                        LockSupport.parkNanos(1_000);
                        continue;
                    }
                    task.get().run();
                } catch (Throwable t) {
                    if (task.isPresent() && task.get() instanceof BExecutorTask<?> bTask) {
                        bTask.getFuture().completeExceptionally(t);
                    }
                    System.err.println("Error in worker thread: " + t.getMessage());
                }
            }
        }
    }

    public static class Builder {
        private String executorName = "LockFreeThreadExecutor";
        private int threadsCount = Runtime.getRuntime().availableProcessors();
        private Function<LockFreeThreadExecutor, Worker> workerSupplier = Worker::new;
        private int maxQueueSize = Integer.MAX_VALUE;

        public Builder setExecutorName(String name) {
            this.executorName = name;
            return this;
        }

        public Builder setThreadsCount(int count) {
            this.threadsCount = count;
            return this;
        }

        public Builder setWorkerSupplier(Function<LockFreeThreadExecutor, Worker> supplier) {
            this.workerSupplier = supplier;
            return this;
        }

        public Builder setMaxQueueSize(int size) {
            this.maxQueueSize = size;
            return this;
        }

        public LockFreeThreadExecutor build() {
            return new LockFreeThreadExecutor(executorName, workerSupplier, threadsCount);
        }
    }

    // Заглушки для остальных методов ExecutorService
    @Override
    public <T> Future<T> submit(Callable<T> task) {
        return null;
    }

    @Override
    public <T> Future<T> submit(Runnable task, T result) {
        return submit((Supplier<T>) () -> {
            task.run();
            return result;
        });
    }

    @Override
    public Future<?> submit(Runnable task) {
        return submit(task, null);
    }

    @Override
    public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks) {
        throw new UnsupportedOperationException("invokeAll not implemented");
    }

    @Override
    public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) {
        throw new UnsupportedOperationException("invokeAll with timeout not implemented");
    }

    @Override
    public <T> T invokeAny(Collection<? extends Callable<T>> tasks) {
        throw new UnsupportedOperationException("invokeAny not implemented");
    }

    @Override
    public <T> T invokeAny(Collection<? extends Callable<T>> tasks, long timeout, TimeUnit unit) {
        throw new UnsupportedOperationException("invokeAny with timeout not implemented");
    }
}
