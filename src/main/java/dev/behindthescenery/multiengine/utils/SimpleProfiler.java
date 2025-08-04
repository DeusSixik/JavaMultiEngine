package dev.behindthescenery.multiengine.utils;

import dev.behindthescenery.multiengine.EngineLogger;
import dev.behindthescenery.multiengine.MultiEngine;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Потокобезопасный профайлер для измерения времени выполнения операций.
 * Поддерживает запуск/останов таймеров по именам, сбор статистики
 * (общее время, среднее, минимальное, максимальное, количество запусков)
 * с возможностью сортировки результатов по среднему времени выполнения.
 */
public class SimpleProfiler {
    // Хранилище таймеров, где ключ — имя таймера, значение — объект Timer
    private final Map<String, Timer> timers = new ConcurrentHashMap<>();

    public EngineLogger getLogger() {
        return MultiEngine.getCurrentExecutor().getLogger();
    }

    /**
     * Порядок сортировки статистики.
     */
    public enum SortOrder {
        ASCENDING, DESCENDING
    }

    /**
     * Внутренний класс для хранения данных о таймере.
     */
    private static class Timer {
        private final String name;
        private final AtomicLong startTime = new AtomicLong(-1); // Время старта текущего замера
        private long totalTimeNs; // Общее время выполнения (в наносекундах)
        private long minTimeNs; // Минимальное время выполнения
        private long maxTimeNs; // Максимальное время выполнения
        private long runCount; // Количество запусков

        Timer(String name) {
            this.name = name;
            this.totalTimeNs = 0;
            this.minTimeNs = Long.MAX_VALUE;
            this.maxTimeNs = 0;
            this.runCount = 0;
        }

        /**
         * Запускает таймер, фиксируя текущее время.
         *
         * @throws IllegalStateException если таймер уже запущен
         */
        synchronized void start() {
            if (startTime.get() != -1) {
                throw new IllegalStateException("Timer '" + name + "' is already running");
            }
            startTime.set(System.nanoTime());
        }

        /**
         * Останавливает таймер, обновляя статистику.
         *
         * @return время выполнения текущего замера (в наносекундах)
         * @throws IllegalStateException если таймер не был запущен
         */
        synchronized long stop() {
            long currentStartTime = startTime.getAndSet(-1);
            if (currentStartTime == -1) {
                throw new IllegalStateException("Timer '" + name + "' was not started");
            }
            long elapsedTimeNs = System.nanoTime() - currentStartTime;
            updateStatistics(elapsedTimeNs);
            return elapsedTimeNs;
        }

        /**
         * Обновляет статистику таймера.
         *
         * @param elapsedTimeNs время выполнения замера
         */
        private synchronized void updateStatistics(long elapsedTimeNs) {
            totalTimeNs += elapsedTimeNs;
            minTimeNs = Math.min(minTimeNs, elapsedTimeNs);
            maxTimeNs = Math.max(maxTimeNs, elapsedTimeNs);
            runCount++;
        }

        /**
         * Возвращает статистику таймера.
         *
         * @return объект TimerStatistics с данными о времени выполнения
         */
        synchronized TimerStatistics getStatistics() {
            return new TimerStatistics(name, totalTimeNs, minTimeNs, maxTimeNs, runCount);
        }
    }

    /**
     * Класс для представления статистики таймера.
     */
    public static class TimerStatistics {
        private final String name;
        private final long totalTimeNs;
        private final long minTimeNs;
        private final long maxTimeNs;
        private final long runCount;

        TimerStatistics(String name, long totalTimeNs, long minTimeNs, long maxTimeNs, long runCount) {
            this.name = name;
            this.totalTimeNs = totalTimeNs;
            this.minTimeNs = minTimeNs == Long.MAX_VALUE ? 0 : minTimeNs;
            this.maxTimeNs = maxTimeNs;
            this.runCount = runCount;
        }

        public String getName() {
            return name;
        }

        public long getTotalTimeNs() {
            return totalTimeNs;
        }

        public long getMinTimeNs() {
            return minTimeNs;
        }

        public long getMaxTimeNs() {
            return maxTimeNs;
        }

        public long getRunCount() {
            return runCount;
        }

        public double getAverageTimeNs() {
            return runCount == 0 ? 0.0 : (double) totalTimeNs / runCount;
        }

        /**
         * Форматирует статистику в читаемом виде.
         *
         * @return строка со статистикой
         */
        @Override
        public String toString() {
            return String.format(
                    "Timer '%s': runCount=%d, totalTimeMs=%.3f, avgTimeMs=%.3f, minTimeMs=%.3f, maxTimeMs=%.3f",
                    name, runCount, totalTimeNs / 1_000_000.0, getAverageTimeNs() / 1_000_000.0,
                    minTimeNs / 1_000_000.0, maxTimeNs / 1_000_000.0
            );
        }
    }

    /**
     * Запускает таймер с указанным именем.
     *
     * @param timerName имя таймера
     * @throws NullPointerException если timerName равен null
     */
    public void start(String timerName) {
        Objects.requireNonNull(timerName, "Timer name cannot be null");
        Timer timer = timers.computeIfAbsent(timerName, Timer::new);
        timer.start();
    }

    /**
     * Останавливает таймер с указанным именем.
     *
     * @param timerName имя таймера
     * @return время выполнения текущего замера (в наносекундах)
     * @throws NullPointerException если timerName равен null
     */
    public long stop(String timerName) {
        Objects.requireNonNull(timerName, "Timer name cannot be null");
        Timer timer = timers.get(timerName);
        if (timer == null) {
            throw new IllegalStateException("Timer '" + timerName + "' does not exist");
        }
        return timer.stop();
    }

    /**
     * Возвращает статистику для таймера с указанным именем.
     *
     * @param timerName имя таймера
     * @return статистика таймера или null, если таймер не существует
     * @throws NullPointerException если timerName равен null
     */
    public TimerStatistics getStatistics(String timerName) {
        Objects.requireNonNull(timerName, "Timer name cannot be null");
        Timer timer = timers.get(timerName);
        return timer != null ? timer.getStatistics() : null;
    }

    /**
     * Возвращает статистику для всех таймеров, отсортированную по среднему времени выполнения.
     *
     * @param sortOrder порядок сортировки (ASCENDING или DESCENDING)
     * @return список статистики всех таймеров
     */
    public List<TimerStatistics> getAllStatistics(SortOrder sortOrder) {
        List<TimerStatistics> statistics = new ArrayList<>();
        timers.forEach((name, timer) -> statistics.add(timer.getStatistics()));
        statistics.sort(Comparator.comparingDouble(TimerStatistics::getAverageTimeNs));
        if (sortOrder == SortOrder.DESCENDING) {
            statistics.reversed();
        }
        return statistics;
    }

    /**
     * Возвращает статистику для всех таймеров.
     *
     * @return карта с именами таймеров и их статистикой
     */
    public Map<String, TimerStatistics> getAllStatisticsMap() {
        Map<String, TimerStatistics> statistics = new ConcurrentHashMap<>();
        timers.forEach((name, timer) -> statistics.put(name, timer.getStatistics()));
        return statistics;
    }

    /**
     * Возвращает статистику для всех таймеров без сортировки.
     *
     * @return список статистики всех таймеров
     */
    public List<TimerStatistics> getAllStatistics() {
        return getAllStatistics(SortOrder.ASCENDING);
    }

    /**
     * Сбрасывает статистику для всех таймеров.
     */
    public void reset() {
        timers.clear();
    }
}
