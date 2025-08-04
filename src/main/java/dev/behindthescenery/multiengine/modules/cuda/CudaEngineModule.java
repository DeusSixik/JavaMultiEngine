package dev.behindthescenery.multiengine.modules.cuda;

import dev.behindthescenery.multiengine.EngineModule;
import dev.behindthescenery.multiengine.ModulesBits;

import java.util.List;

public class CudaEngineModule implements EngineModule {


    @Override
    public void onLoad(List<Runnable> shutdownTasks) {

    }

    @Override
    public boolean canLoad() {
        return false;
    }

    @Override
    public int getModuleBits() {
        return ModulesBits.NVIDIA_CUDA;
    }
}
