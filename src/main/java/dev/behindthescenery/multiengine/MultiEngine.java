package dev.behindthescenery.multiengine;

import dev.behindthescenery.multiengine.basic.DefaultExecutor;
import dev.behindthescenery.multiengine.modules.cuda.CudaEngineModule;
import dev.behindthescenery.multiengine.modules.multithreading.MultiThreadingEngineModule;
import dev.behindthescenery.multiengine.modules.tracy.TracyEngineModule;

import java.util.*;

public class MultiEngine {

    private static EngineExecutor currentExecutor;
    private static boolean initialed = false;

    private static int loadedModules = 0;
    private static Queue<EngineModule> enabledModuels = new LinkedList<>();

    public static void initialize() {
        initialize(null);
    }

    public static void initialize(EngineExecutor currentExecutor) {
        if(initialed) return;
        if(currentExecutor != null)
            setExecutor(currentExecutor);

        if(MultiEngine.currentExecutor == null) {
            MultiEngine.setExecutor(new DefaultExecutor());
            getCurrentExecutor().getLogger().warn("More than one 'EngineExecutor' has not been load, and therefore the default 'EngineExecutor' will be loaded.");
        }

        loadedModules = getCurrentExecutor().getActiveModules();

        loadModules();

        initialed = true;
    }

    public static void initializeWithTest(EngineExecutor currentExecutor) {
        initialize(currentExecutor);
        for (EngineModule loadDefaultsModulesConstruct : loadDefaultsModulesConstructs()) {
            loadDefaultsModulesConstruct.invokeTest();
        }

    }

    private static Collection<EngineModule> loadDefaultsModulesConstructs() {
        List<EngineModule> moduleList = new ArrayList<>();
        moduleList.add(new TracyEngineModule());
        moduleList.add(new CudaEngineModule());
        moduleList.add(new MultiThreadingEngineModule());
        return moduleList;
    }

    private static void loadModules() {
        List<Runnable> shutdownTasks = new ArrayList<>();
        Collection<EngineModule> engineModules = loadDefaultsModulesConstructs();

        int finalLoadedModules = 0;

        for (EngineModule engineModule : engineModules) {
            if((loadedModules & engineModule.getModuleBits()) != 0 && engineModule.canLoad()) {
                engineModule.onLoad(shutdownTasks);
                enabledModuels.add(engineModule);
                finalLoadedModules |= engineModule.getModuleBits();
                getCurrentExecutor().getLogger().info("Enabled MultiEngine Module: " + engineModule.getClass().getName());
            } else {
                getCurrentExecutor().getLogger().info("Disabled MultiEngine Module: " + engineModule.getClass().getName());
            }
        }

        loadedModules = finalLoadedModules;

        if(shutdownTasks.isEmpty()) return;
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            shutdownTasks.forEach(Runnable::run);
        }, "MultiEngine Shutdown"));
    }

    public static void setExecutor(EngineExecutor engineExecutor) {
        if(currentExecutor != null)
            return;
        currentExecutor = engineExecutor;
    }

    public static EngineExecutor getCurrentExecutor() {
        return currentExecutor;
    }

    public static boolean isTracyProfileLoaded() {
        return (loadedModules & ModulesBits.TRACY_PROFILER) != 0;
    }
}
