package dev.behindthescenery.multiengine.modules.multithreading.test;

import com.lmax.disruptor.EventFactory;
import com.lmax.disruptor.EventHandler;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.YieldingWaitStrategy;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import com.lmax.disruptor.util.DaemonThreadFactory;
import com.mfk.lockfree.list.LockFreeList;
import dev.behindthescenery.multiengine.EngineLogger;
import dev.behindthescenery.multiengine.modules.multithreading.executors.BaseThreadExecutor;
import dev.behindthescenery.multiengine.modules.multithreading.executors.ConcurrentThreadExecutor;
import dev.behindthescenery.multiengine.modules.multithreading.executors.LockFreeThreadExecutor;
import dev.behindthescenery.multiengine.modules.multithreading.utils.collections.*;
import dev.behindthescenery.multiengine.utils.SimpleProfiler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class CollectionTest {

    public static final int OPERATION_THREAD = 99;

    public static void test(EngineLogger logger) {
        SimpleProfiler profiler = new SimpleProfiler();

        int runCounts = 100;
        final int tasks = Runtime.getRuntime().availableProcessors() * 128;
        final int operations = tasks * OPERATION_THREAD;
        
        List<ThreadTest> threadTests = new ArrayList<>();
        threadTests.add(new LibThreadTest("LockFree Collection 32 Thread " + operations + " Tasks",
                Runtime.getRuntime().availableProcessors(),
                tasks)
        );
        threadTests.add(new LibThreadTest("LockFree Collection 16 Threads " + operations + " Tasks",
                Runtime.getRuntime().availableProcessors() / 2,
                tasks)
        );
        threadTests.add(new LibThreadTest("LockFree Collection 8 Threads " + operations + " Tasks",
                Runtime.getRuntime().availableProcessors() / 4,
                tasks)
        );
        threadTests.add(new LibThreadTest("LockFree Collection 4 Thread " + operations + " Tasks",
                Runtime.getRuntime().availableProcessors() / 8,
                tasks)
        );
        threadTests.add(new LibThreadTest("LockFree Collection 1 Thread " + operations + " Tasks",
                1,
                tasks)
        );

//        threadTests.add(new DisruptorThreadTest("CAS Cached Collection 32 Thread " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors(),
//                tasks, CasCachedArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS Cached Collection 16 Threads " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 2,
//                tasks, CasCachedArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS Cached Collection 8 Threads " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 4,
//                tasks, CasCachedArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS Cached Collection 4 Thread " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 8,
//                tasks, CasCachedArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS Cached Collection 1 Thread " + operations + " Tasks",
//                1,
//                tasks, CasCachedArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS ABA Safe Collection 32 Thread " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors(),
//                tasks, CasABASafaArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS ABA Safe Collection 16 Threads " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 2,
//                tasks, CasABASafaArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS ABA Safe Collection 8 Threads " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 4,
//                tasks, CasABASafaArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS ABA Safe Collection 4 Thread " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 8,
//                tasks, CasABASafaArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS ABA Safe Collection 1 Thread " + operations + " Tasks",
//                1,
//                tasks, CasABASafaArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS Collection 32 Thread " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors(),
//                tasks, CasArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS Collection 16 Threads " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 2,
//                tasks, CasArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS Collection 8 Threads " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 4,
//                tasks, CasArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS Collection 4 Thread " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 8,
//                tasks, CasArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("CAS Collection 1 Thread " + operations + " Tasks",
//                1,
//                tasks, CasArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("Synchronized Collection 32 Thread " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors(),
//                tasks, SynchronizedSimpleArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("Synchronized Collection 16 Threads " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 2,
//                tasks, SynchronizedSimpleArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("Synchronized Collection 8 Threads " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 4,
//                tasks, SynchronizedSimpleArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("Synchronized Collection 4 Thread " + operations + " Tasks",
//                Runtime.getRuntime().availableProcessors() / 8,
//                tasks, SynchronizedSimpleArray::new)
//        );
//        threadTests.add(new DisruptorThreadTest("Synchronized Collection 1 Thread " + operations + " Tasks",
//                1,
//                tasks, SynchronizedSimpleArray::new)
//        );

        for (ThreadTest test : threadTests) {
            System.out.println("Start task: " + test.getName());
            for (int i = 0; i < runCounts; i++) {
                test.invoke(profiler);
            }
        }

        System.out.println();
        System.out.println("---- TEST RESULTS ----");

        for (ThreadTest test : threadTests) {
            System.out.println(test.name + ": " + (test.isSuccess() ? "SUCCESS" : "FAIL") + " = " + test.getMessage());
        }

        System.out.println();
        System.out.println("---- PROFILER RESULTS ----");

        profiler.getAllStatistics(SimpleProfiler.SortOrder.ASCENDING).forEach(System.out::println);
    }

    protected static class ThreadTest {

        protected String name;
        protected int threadForTask;
        protected int treadAccess;

        protected boolean isSuccess;
        protected String message = "";

        public ThreadTest(String name, int threadForTask, int treadAccess) {
            this.threadForTask = threadForTask;
            this.treadAccess = treadAccess;
            this.name = name;
        }

        public void invoke(SimpleProfiler profiler) {

        }

        public String getName() {
            return name;
        }

        public boolean isSuccess() {
            return isSuccess;
        }

        public String getMessage() {
            return message;
        }
    }

    protected static class LibThreadTest extends ThreadTest {

        public LibThreadTest(String name, int threadForTask, int treadAccess) {
            super(name, threadForTask, treadAccess);
        }

        @Override
        public void invoke(SimpleProfiler profiler) {
            LockFreeThreadExecutor executor = LockFreeThreadExecutor.builder().setExecutorName("Test Executor").setThreadsCount(threadForTask).build();
            LockFreeList<Integer> simpleArray = LockFreeList.newList();
            Collection<Future<?>> futures = new ArrayList<>();
            final int max = OPERATION_THREAD;

            profiler.start(name);

            AtomicInteger baseValue = new AtomicInteger(0);

            for (int i = 0; i < treadAccess; i++) {
                final int start = baseValue.getAndAdd(max);
                futures.add(executor.submit(() -> {
                    for (int j = 0; j < max; j++) {
                        int value = start + j;
                        simpleArray.append(value);
                    }
                }));
            }

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    isSuccess = false;
                    message = "Test interrupted: " + e.getMessage();
                    profiler.stop(name);
                    return;
                } catch (ExecutionException e) {
                    isSuccess = false;
                    message = "Test failed: " + e.getMessage();
                    profiler.stop(name);
                    return;
                }
            }

//            futures.clear();
//            baseValue.lazySet(0);
//
//            for (int i = 0; i < treadAccess; i++) {
//                final int start = baseValue.getAndAdd(max);
//                futures.add(executor.submit(() -> {
//                    for (int j = 0; j < max; j++) {
//                        int value = start + j;
//                        int d1 = simpleArray.get(value);
//                    }
//                }));
//            }
//
//            for (Future<?> future : futures) {
//                try {
//                    future.get();
//                } catch (InterruptedException e) {
//                    Thread.currentThread().interrupt();
//                    isSuccess = false;
//                    message = "Test interrupted: " + e.getMessage();
//                    profiler.stop(name);
//                    return;
//                } catch (ExecutionException e) {
//                    isSuccess = false;
//                    message = "Test failed: " + e.getMessage();
//                    profiler.stop(name);
//                    return;
//                }
//            }

            profiler.stop(name);

            executor.shutdown();

            int expectedSize = max * treadAccess;
            if (simpleArray.size() != expectedSize) {
                isSuccess = false;
                message = "Expected size: " + expectedSize + ", but got: " + simpleArray.size();
                return;
            }
            isSuccess = true;
            message = "Total elements: " + simpleArray.size();
        }
    }

    protected static class ArrayThreadTest extends ThreadTest {
        protected Supplier<? extends SimpleCollection<Integer>> supplier;

        public ArrayThreadTest(String name, int threadForTask, int treadAccess, Supplier<? extends SimpleCollection<Integer>> supplier) {
            super(name, threadForTask, treadAccess);
            this.supplier = supplier;
        }

        @Override
        public void invoke(SimpleProfiler profiler) {
            BaseThreadExecutor executor = new BaseThreadExecutor("Test", BaseThreadExecutor.Worker::new, new LinkedBlockingQueue<>(), threadForTask);
            SimpleCollection<Integer> simpleArray = supplier.get();
            Collection<Future<?>> futures = new ArrayList<>();
            final int max = OPERATION_THREAD;

            profiler.start(name);

            AtomicInteger baseValue = new AtomicInteger(0);

            for (int i = 0; i < treadAccess; i++) {
                final int start = baseValue.getAndAdd(max);
                futures.add(executor.submit(() -> {
                    for (int j = 0; j < max; j++) {
                        int value = start + j;
                        simpleArray.add(value);
                    }
                }));
            }

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    isSuccess = false;
                    message = "Test interrupted: " + e.getMessage();
                    profiler.stop(name);
                    return;
                } catch (ExecutionException e) {
                    isSuccess = false;
                    message = "Test failed: " + e.getMessage();
                    profiler.stop(name);
                    return;
                }
            }

//            futures.clear();
//            baseValue.lazySet(0);
//
//            for (int i = 0; i < treadAccess; i++) {
//                final int start = baseValue.getAndAdd(max);
//                futures.add(executor.submit(() -> {
//                    for (int j = 0; j < max; j++) {
//                        int value = start + j;
//                        int d1 = simpleArray.get(value);
//                    }
//                }));
//            }
//
//            for (Future<?> future : futures) {
//                try {
//                    future.get();
//                } catch (InterruptedException e) {
//                    Thread.currentThread().interrupt();
//                    isSuccess = false;
//                    message = "Test interrupted: " + e.getMessage();
//                    profiler.stop(name);
//                    return;
//                } catch (ExecutionException e) {
//                    isSuccess = false;
//                    message = "Test failed: " + e.getMessage();
//                    profiler.stop(name);
//                    return;
//                }
//            }

            profiler.stop(name);

            executor.shutdown();

            int expectedSize = max * treadAccess;
            if (simpleArray.size() != expectedSize) {
                isSuccess = false;
                message = "Expected size: " + expectedSize + ", but got: " + simpleArray.size();
                return;
            }
            isSuccess = true;
            message = "Total elements: " + simpleArray.size();
        }

    }

    protected static class DisruptorThreadTest extends ThreadTest {
        protected Supplier<? extends SimpleCollection<Integer>> supplier;

        // Событие для Disruptor
        private static class ValueEvent {
            private int value;

            public void setValue(int value) {
                this.value = value;
            }

            public int getValue() {
                return value;
            }

            public static final EventFactory<ValueEvent> EVENT_FACTORY = ValueEvent::new;
        }

        // Обработчик событий для добавления в коллекцию
        private static class ValueEventHandler implements EventHandler<ValueEvent> {
            private final SimpleCollection<Integer> collection;
            private final CountDownLatch latch;
            private final EngineLogger logger;
            private final int expectedEvents;
            private int processedEvents = 0;

            public ValueEventHandler(SimpleCollection<Integer> collection, int expectedEvents, EngineLogger logger) {
                this.collection = collection;
                this.expectedEvents = expectedEvents;
                this.latch = new CountDownLatch(expectedEvents);
                this.logger = logger;
            }

            @Override
            public void onEvent(ValueEvent event, long sequence, boolean endOfBatch) {
                try {
                    collection.add(event.getValue());
                    processedEvents++;
                } catch (Exception e) {
                    logger.error("Error processing event: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            }

            public void awaitCompletion(long timeout, TimeUnit unit) throws InterruptedException, TimeoutException {
                if (!latch.await(timeout, unit)) {
                    logger.error("Timed out waiting for event processing. Processed: " + processedEvents + ", Expected: " + expectedEvents);
                    throw new TimeoutException("Timed out waiting for event processing");
                }
            }
        }

        public DisruptorThreadTest(String name, int threadForTask, int treadAccess, Supplier<? extends SimpleCollection<Integer>> supplier) {
            super(name, threadForTask, treadAccess);
            this.supplier = supplier;
        }

        @Override
        public void invoke(SimpleProfiler profiler) {
            // Создаем коллекцию
            SimpleCollection<Integer> simpleArray = supplier.get();
            int expectedSize = treadAccess * OPERATION_THREAD;

            // Настройка Disruptor
            int bufferSize = 524288; // Увеличенный размер буфера (2^19)
            Disruptor<ValueEvent> disruptor = new Disruptor<>(
                    ValueEvent.EVENT_FACTORY,
                    bufferSize,
                    DaemonThreadFactory.INSTANCE,
                    ProducerType.MULTI,
                    new YieldingWaitStrategy()
            );

            // Настраиваем обработчик
            ValueEventHandler handler = new ValueEventHandler(simpleArray, expectedSize, profiler.getLogger());
            disruptor.handleEventsWith(handler);

            // Запускаем Disruptor
            RingBuffer<ValueEvent> ringBuffer = disruptor.start();

            // Запускаем производителей
            ExecutorService executor = Executors.newFixedThreadPool(threadForTask);
            Collection<Future<?>> futures = new ArrayList<>();
            final int max = OPERATION_THREAD;
            AtomicInteger baseValue = new AtomicInteger(0);

            profiler.start(name);

            for (int i = 0; i < treadAccess; i++) {
                final int start = baseValue.getAndAdd(max);
                futures.add(executor.submit(() -> {
                    for (int j = 0; j < max; j++) {
                        int value = start + j;
                        try {
                            long sequence = ringBuffer.next();
                            try {
                                ValueEvent event = ringBuffer.get(sequence);
                                event.setValue(value);
                            } finally {
                                ringBuffer.publish(sequence);
                            }
                        } catch (Exception e) {
                            profiler.getLogger().error("Failed to publish event: " + e.getMessage());
                            throw new RuntimeException(e);
                        }
                    }
                }));
            }

            // Ждем завершения всех производителей
            for (Future<?> future : futures) {
                try {
                    future.get(30, TimeUnit.SECONDS); // Увеличенный таймаут
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    isSuccess = false;
                    message = "Test interrupted: " + e.getMessage();
                    profiler.getLogger().error(message);
                    profiler.stop(name);
                    cleanup(disruptor, executor, profiler);
                    return;
                } catch (ExecutionException | TimeoutException e) {
                    isSuccess = false;
                    message = "Test failed: " + e.getMessage();
                    profiler.getLogger().error(message);
                    profiler.stop(name);
                    cleanup(disruptor, executor, profiler);
                    return;
                }
            }

            // Ждем завершения обработки всех событий
            try {
                handler.awaitCompletion(30, TimeUnit.SECONDS); // Увеличенный таймаут
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                isSuccess = false;
                message = "Test interrupted while awaiting completion: " + e.getMessage();
                profiler.getLogger().error(message);
                profiler.stop(name);
                cleanup(disruptor, executor, profiler);
                return;
            } catch (TimeoutException e) {
                isSuccess = false;
                message = "Test timed out while awaiting completion: " + e.getMessage();
                profiler.getLogger().error(message);
                profiler.stop(name);
                cleanup(disruptor, executor, profiler);
                return;
            }

            profiler.stop(name);

            // Останавливаем ресурсы
            cleanup(disruptor, executor, profiler);

            // Проверяем корректность
            if (simpleArray.size() != expectedSize) {
                isSuccess = false;
                message = "Expected size: " + expectedSize + ", but got: " + simpleArray.size();
                profiler.getLogger().error(message);
                return;
            }
            isSuccess = true;
            message = "Total elements: " + simpleArray.size();
        }

        private void cleanup(Disruptor<ValueEvent> disruptor, ExecutorService executor, SimpleProfiler profiler) {
            try {
                disruptor.shutdown(5, TimeUnit.SECONDS);
            } catch (Exception e) {
                profiler.getLogger().error("Failed to shutdown Disruptor: " + e.getMessage());
            }
            try {
                executor.shutdown();
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                    profiler.getLogger().warn("ExecutorService did not terminate gracefully");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                executor.shutdownNow();
                profiler.getLogger().error("Interrupted during executor shutdown: " + e.getMessage());
            }
        }
    }
}
