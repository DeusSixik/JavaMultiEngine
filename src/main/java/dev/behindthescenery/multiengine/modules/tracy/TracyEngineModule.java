package dev.behindthescenery.multiengine.modules.tracy;

import dev.behindthescenery.multiengine.EngineModule;
import dev.behindthescenery.multiengine.ModulesBits;
import io.github.benjaminamos.tracy.Tracy;

import java.util.List;

public class TracyEngineModule implements EngineModule {


    @Override
    public void onLoad(List<Runnable> shutdownTasks) {
        Tracy.startupProfilerSafe();
        shutdownTasks.add(Tracy::shutdownProfilerSafe);
    }

    @Override
    public boolean canLoad() {
        return true;
    }

    @Override
    public int getModuleBits() {
        return ModulesBits.TRACY_PROFILER;
    }
}
