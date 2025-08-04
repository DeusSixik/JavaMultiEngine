package dev.behindthescenery.multiengine.modules.multithreading.executors;

import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;

public class BaseThreadExecutor implements Executor {

    protected Queue<Runnable> executableTasks;
    protected Thread[] workerThreads;
    protected int threadsCount;
    protected AtomicBoolean isShutdown;

    public BaseThreadExecutor(String executorName, Function<BaseThreadExecutor, Worker> workerSupplier, Queue<Runnable> runnableQueue, int threadsCount) {
        this.executableTasks = runnableQueue;
        this.workerThreads = new Thread[threadsCount];
        this.threadsCount = threadsCount;
        this.isShutdown = new AtomicBoolean(false);

        for (int i = 0; i < threadsCount; i++) {
            workerThreads[i] = new Thread(workerSupplier.apply(this), executorName + ": " + i);
            workerThreads[i].start();
        }
    }

    @Override
    public void execute(Runnable command) {
        if (isShutdown.get()) {
            throw new IllegalStateException("Executor is shut down");
        }

        if (command != null) {
            executableTasks.add(BExecutorTask.createVoid(command));
        }
    }

    public CompletableFuture<Void> submit(Runnable runnable) {
        BExecutorTask<Void> task = BExecutorTask.createVoid(runnable);
        execute(task);
        return task.getFuture();
    }

    public <T> CompletableFuture<T> submit(Supplier<T> supplier) {
        BExecutorTask<T> task = new BExecutorTask<>(supplier);
        execute(task);
        return task.getFuture();
    }

    public void shutdown() {
        if(stopThreads()) {
            isShutdown.set(true);
        }
    }

    protected boolean stopThreads() {
        if (!isShutdown.get()) {
            for (Thread threadWorker : workerThreads) {
                if (!threadWorker.isInterrupted()) {
                    try {
                        threadWorker.interrupt();
                        threadWorker.join();
                    } catch (InterruptedException ignored) {}
                }
            }

            return true;
        }

        return false;
    }

    public BaseThreadExecutor shutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
        return this;
    }

    public static class Worker implements Runnable {

        protected BaseThreadExecutor executor;
        public Worker(BaseThreadExecutor executor) {
            this.executor = executor;
        }

        @Override
        public void run() {
            while (true) {
                if (Thread.currentThread().isInterrupted() || executor.isShutdown.get()) {
                    if(executor.executableTasks.isEmpty())
                        break;
                }

                try {
                    Runnable task = executor.executableTasks.peek();
                    if(task == null) continue;
                    task.run();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
