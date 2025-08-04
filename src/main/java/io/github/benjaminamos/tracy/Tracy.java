package io.github.benjaminamos.tracy;

import dev.behindthescenery.multiengine.MultiEngine;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Queue;

/**
 * JNI класс для Tracy. Рекомендуется использовать Safe методы
 */
public class Tracy {
    public static final String TRACY_LIB_NAME = "tracy-jni-amd64";
    public static final ZoneContext NULL = new ZoneContext(0,0);
    public static final long NULL_LONG = 0;

    private static boolean isStarted = false;
    private static boolean isLoaded = false;
    private static boolean isFrameSwitch = false;

    private static final ThreadLocal<Queue<ZoneContext>> LAST_CONTEXT = ThreadLocal.withInitial(LinkedList::new);

    protected Tracy() {}

    private static void loadLibFromResources() {
        if(isLoaded) return;

        try {
            String libName = System.mapLibraryName(TRACY_LIB_NAME);
            InputStream in = Tracy.class.getResourceAsStream("/native/" + libName);
            File tempFile = Files.createTempFile("lib", libName).toFile();
            Files.copy(Objects.requireNonNull(in), tempFile.getAbsoluteFile().toPath(), StandardCopyOption.REPLACE_EXISTING);
            in.close();
            System.load(tempFile.getAbsolutePath());
            tempFile.deleteOnExit();
            isLoaded = true;
        } catch (IOException e) {
            MultiEngine.getCurrentExecutor().getLogger().error(e.getMessage(), e);
            throw new RuntimeException("Couldn't load library", e);
        }
    }

    /**
     * Вызываеться для загрзуки DLL файлов профайлера
     */
    public static void loadLibrary() throws TracyException {
        loadLibFromResources();
    }

    /**
     * Вызываеться для запуска Tracy Server. Если Tracy не загружен выбросит исключение {@link Tracy.TracyException}.
     * По хорошему вызывать при загрузке мода
     */
    public static void startupProfilerSafe() {
        try {
            if (!isLoaded())
                loadLibrary();

            if (isStarted()) return;
            startupProfiler();
            isStarted = true;
        } catch (Exception e) {
            MultiEngine.getCurrentExecutor().getLogger().error("Error when try start Profiler: Tracy {}", String.valueOf(e));
        }
    }

    /**
     * Останавливает Tracy Server.
     * Вызывайте когда вы хотите выключить Profiler
     */
    public static void shutdownProfilerSafe() {
        if(!isStarted()) return;
        shutdownProfiler();
        isStarted = false;
    }

    /**
     * Указывает начало зоны профилирования
     * @param sourceLocation ID ссылки на зону профилирования. Для создания смотрите {@link Tracy#allocSourceLocation}
     * @param active Активная зона или нет. {@code 1 - активно, 0 - неактивно}. Это значит что если выключено то Profiler
     * не будет учитывать этот участок
     * @return Ссылка на зону для дальнейшего завершения {@link Tracy#zoneEnd}. Вернёт {@link Tracy#NULL} если профайлер выключен
     */
    public static ZoneContext zoneBeginSafe(long sourceLocation, int active) {
        if(!isStarted() || active == 0) return NULL;
        return zoneBegin(sourceLocation, active);
    }


    /**
     * Указывает на окончание зоны профилирования
     * @param zoneContext Ссылка на зону профилирования полученая из {@link Tracy#zoneBegin}
     */
    public static void zoneEndSafe(ZoneContext zoneContext) {
        if(zoneContext == null || !isStarted() || zoneContext == NULL) return;
        zoneEnd(zoneContext);
    }

    public static long allocSourceLocationSafe(int line, String source, String function, String name, int colour) {
        return allocSourceLocationSafe(line, source, function, name, colour, true);
    }

    public static long allocSourceLocationSafe(int line, String source, String function, String name, int colour, boolean isActive) {
        if(!isStarted() || !isActive) return NULL_LONG;
        return allocSourceLocation(line, source, function, name, colour);
    }

    /**
     * Выделяет память для зоны профилирование и возвращет её ID. {@code Учтите что набор данных должен быть уникальным и не
     * пофторяться за цикл}
     * @param line Номер строки
     * @param source Имя файла
     * @param function Функция
     * @param name Имя зоны
     * @param colour Цвет
     * @return ID зоны профилирования
     *
     * <p>Пример использования:</p>
     * <pre>{@code
     * long zoneId = Tracy.allocSourceLocation(
     *    240,                     // Номер строки
     *    "MinecraftClient.java",  // Имя файла
     *    "update",                // Имя функции
     *    "Client Update",         // Имя зоны
     *    0xFF0000                 // Цвет (красный)
     * );
     *
     * Tracy.ZoneContext zoneContext = Tracy.zoneBeginSafe(zoneId, 1);
     * //... Code
     * Tracy.zoneEndSafe(zoneContext);
     * }</pre>
     */
    public static native long allocSourceLocation(int line, String source, String function, String name, int colour);

    public static void markFrameStart() {
        if(!isFrameSwitch) return;
        isFrameSwitch = false;
    }

    public static void markFrameEnd() {
        if(!isFrameSwitch && isStarted()) markFrame();
        isFrameSwitch = true;
    }

    /**
     * Говорит профайлеру о начале нового кадра
     */
    public static native void markFrame();

    /**
     * Проверяет подключён ли кто-то Tracy Server
     */
    public static native boolean isConnected();

    public static boolean isLoaded() {
        return isLoaded;
    }

    public static boolean isStarted() {
        return isStarted;
    }

    public static ZoneContext zoneSafePush(long sourceLocation, int active) {
        ZoneContext context = zoneBeginSafe(sourceLocation, active);
        LAST_CONTEXT.get().add(context);
        return context;
    }

    public static void zoneSafePop() {
        ZoneContext context = LAST_CONTEXT.get().poll();
        if(context == null) return;
        zoneEndSafe(context);
    }

    //////////////////////////////////////////////////
    ////         NATIVES UNSAFE                  ////
    //////////////////////////////////////////////////

    public static native void startupProfiler();
    public static native void shutdownProfiler();
    public static native ZoneContext zoneBegin(long sourceLocation, int active);
    public static native void zoneEnd(ZoneContext zoneContext);

    public record ZoneContext(int id, int active) { }

    public static class TracyException extends Exception {
        public TracyException() {
        }

        public TracyException(String message) {
            super(message);
        }

        public TracyException(String message, Throwable cause) {
            super(message, cause);
        }

        public TracyException(Throwable cause) {
            super(cause);
        }

        public TracyException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
            super(message, cause, enableSuppression, writableStackTrace);
        }
    }
}
