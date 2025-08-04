package dev.behindthescenery.multiengine;

import java.util.List;

public interface EngineModule {

    void onLoad(List<Runnable> shutdownTasks);
    boolean canLoad();

    default void invokeTest() {}

    int getModuleBits();
}
