package dev.behindthescenery.multiengine.modules.cuda;

import dev.behindthescenery.multiengine.EngineExecutor;
import dev.behindthescenery.multiengine.EngineLogger;
import dev.behindthescenery.multiengine.MultiEngine;
import dev.behindthescenery.multiengine.test.JCudaTestUtils;
import jcuda.CudaException;
import jcuda.driver.*;

import java.io.IOException;

import static jcuda.driver.JCudaDriver.*;


public abstract class JCudaAbstractKernel {

    private static final EngineLogger logger = MultiEngine.getCurrentExecutor().createLogger(JCudaAbstractKernel.class.getName());

    private CUcontext context;
    private CUmodule module;

    /**
     * Инициализирует CUDA, компилирует .cu файл в PTX, загружает модуль
     * и возвращает указатель на функцию ядра.
     *
     * @param cuFileName   Имя .cu файла
     * @param functionName Имя функции ядра
     * @return Функция ядра (CUfunction)
     * @throws CudaException Если произошла ошибка CUDA
     * @throws IOException  Если произошла ошибка при компиляции PTX
     */
    public final CUfunction initialize(String cuFileName, String functionName)
            throws CudaException, IOException {
        logger.info("Инициализация CUDA для файла {} и функции {}", cuFileName, functionName);

        // Включение исключений для упрощения обработки ошибок
        JCudaDriver.setExceptionsEnabled(true);

        // Инициализация CUDA и создание контекста
        cuInit(0);
        CUdevice device = new CUdevice();
        cuDeviceGet(device, 0);
        context = new CUcontext();
        cuCtxCreate(context, 0, device);
        logger.debug("Контекст CUDA создан для устройства {}", device);

        // Компиляция .cu файла в PTX
        String ptxFileName = JCudaTestUtils.preparePtxFile(cuFileName);
        logger.debug("PTX файл создан: {}", ptxFileName);

        // Загрузка PTX модуля
        module = new CUmodule();
        cuModuleLoad(module, ptxFileName);
        logger.debug("Модуль PTX загружен");

        // Получение указателя на функцию ядра
        CUfunction function = new CUfunction();
        cuModuleGetFunction(function, module, functionName);
        logger.debug("Функция ядра {} получена", functionName);

        return function;
    }

    /**
     * Освобождает ресурсы CUDA (модуль и контекст).
     * Должен вызываться после завершения работы с ядром.
     */
    public void cleanup() {
        try {
            if (module != null) {
                cuModuleUnload(module);
                logger.debug("Модуль CUDA освобожден");
                module = null;
            }
            if (context != null) {
                cuCtxDestroy(context);
                logger.debug("Контекст CUDA освобожден");
                context = null;
            }
        } catch (CudaException e) {
            logger.error("Ошибка при освобождении ресурсов CUDA: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Возвращает текущий модуль CUDA для использования в подклассах, если требуется.
     *
     * @return Текущий CUmodule или null, если не инициализирован
     */
    protected CUmodule getModule() {
        return module;
    }

    /**
     * Возвращает текущий контекст CUDA для использования в подклассах, если требуется.
     *
     * @return Текущий CUcontext или null, если не инициализирован
     */
    protected CUcontext getContext() {
        return context;
    }
}
