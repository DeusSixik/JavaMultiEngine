package dev.behindthescenery.multiengine;

public class ModulesBits {

    public static final int TRACY_PROFILER = 1;
    public static final int NVIDIA_CUDA = 2 << 1;
    public static final int MULTITHREADING = 3 << 1;

    public static final int ALL = TRACY_PROFILER | NVIDIA_CUDA;
}
