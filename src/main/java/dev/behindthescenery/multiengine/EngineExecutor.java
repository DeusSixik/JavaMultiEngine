package dev.behindthescenery.multiengine;

public interface EngineExecutor {

    EngineLogger getLogger();
    EngineLogger createLogger(String name);

    String getName();

    default int getActiveModules() {
        return 0;
    }
}
