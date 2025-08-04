package dev.behindthescenery.multiengine.test;

import jcuda.CudaException;
import jcuda.Pointer;
import jcuda.Sizeof;
import jcuda.driver.*;

import java.io.IOException;

import static jcuda.driver.JCudaDriver.*;

import dev.behindthescenery.multiengine.modules.cuda.JCudaAbstractKernel;

public class VectorMultiplyTest extends JCudaAbstractKernel {

    public void runTest() throws CudaException, IOException {
        // Инициализация ядра
        CUfunction function = initialize("vector_multiply.cu", "runKernel");

        // Подготовка данных
        int size = 1000;
        float[] input = new float[size];
        float[] output = new float[size];
        for (int i = 0; i < size; i++) {
            input[i] = i;
        }

        // Выделение памяти на устройстве
        CUdeviceptr d_input = new CUdeviceptr();
        cuMemAlloc(d_input, size * Sizeof.FLOAT);
        CUdeviceptr d_output = new CUdeviceptr();
        cuMemAlloc(d_output, size * Sizeof.FLOAT);

        // Копирование входных данных на устройство
        cuMemcpyHtoD(d_input, Pointer.to(input), size * Sizeof.FLOAT);

        // Подготовка параметров ядра
        Pointer kernelParams = Pointer.to(
                Pointer.to(d_input),
                Pointer.to(d_output),
                Pointer.to(new int[]{size})
        );

        // Запуск ядра
        int blockSize = 256;
        int gridSize = (size + blockSize - 1) / blockSize;
        cuLaunchKernel(function,
                gridSize, 1, 1,      // Размеры сетки
                blockSize, 1, 1,     // Размеры блока
                0, null,             // Динамическая память и поток
                kernelParams, null
        );
        cuCtxSynchronize();

        // Копирование результата обратно
        cuMemcpyDtoH(Pointer.to(output), d_output, size * Sizeof.FLOAT);

        // Проверка результата
        boolean success = true;
        for (int i = 0; i < size; i++) {
            if (Math.abs(output[i] - input[i] * 2.0f) > 1e-5) {
                System.out.printf("Ошибка: input[%d]=%.1f, output[%d]=%.1f (ожидалось %.1f)\n",
                        i, input[i], i, output[i], input[i] * 2.0f);
                success = false;
            }
        }
        System.out.println(success ? "Тест пройден успешно" : "Тест не пройден");

        // Освобождение памяти
        cuMemFree(d_input);
        cuMemFree(d_output);
    }
}
