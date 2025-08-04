package dev.behindthescenery.multiengine.basic;

import dev.behindthescenery.multiengine.EngineExecutor;
import dev.behindthescenery.multiengine.EngineLogger;
import dev.behindthescenery.multiengine.ModulesBits;

public class DefaultExecutor implements EngineExecutor {

    private final DefaultLogger defaultLogger = new DefaultLogger();

    @Override
    public EngineLogger getLogger() {
        return defaultLogger;
    }

    @Override
    public EngineLogger createLogger(String name) {
        return new DefaultLogger();
    }

    @Override
    public String getName() {
        return "DefaultExecutor";
    }

    @Override
    public int getActiveModules() {
        return ModulesBits.MULTITHREADING;
    }
}
