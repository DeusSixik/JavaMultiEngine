package dev.behindthescenery.multiengine.modules.multithreading;

import dev.behindthescenery.multiengine.EngineModule;
import dev.behindthescenery.multiengine.ModulesBits;
import dev.behindthescenery.multiengine.MultiEngine;
import dev.behindthescenery.multiengine.modules.multithreading.test.CollectionTest;

import java.util.List;

public class MultiThreadingEngineModule implements EngineModule {


    @Override
    public void onLoad(List<Runnable> shutdownTasks) {}

    @Override
    public void invokeTest() {
        CollectionTest.test(MultiEngine.getCurrentExecutor().getLogger());
    }

    @Override
    public boolean canLoad() {
        return true;
    }

    @Override
    public int getModuleBits() {
        return ModulesBits.MULTITHREADING;
    }


}
