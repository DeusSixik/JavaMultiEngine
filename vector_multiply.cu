#include <stdio.h>
#include <cuda_runtime.h>

// Макрос для проверки ошибок CUDA
#define CUDA_CHECK(call) \
    do { \
        cudaError_t err = call; \
        if (err != cudaSuccess) { \
            fprintf(stderr, "CUDA error in %s:%d: %s\n", __FILE__, __LINE__, cudaGetErrorString(err)); \
            exit(EXIT_FAILURE); \
        } \
    } while (0)

// CUDA ядро для умножения элементов массива на 2
__global__ void multiplyByTwo(float *input, float *output, int size) {
    int idx = blockIdx.x * blockDim.x + threadIdx.x;
    if (idx < size) {
        output[idx] = input[idx] * 2.0f;
    }
}

// Функция, вызываемая из JCuda
extern "C" void runKernel(float *input, float *output, int size) {
    float *d_input, *d_output;

    // Выделение памяти на устройстве
    CUDA_CHECK(cudaMalloc(&d_input, size * sizeof(float)));
    CUDA_CHECK(cudaMalloc(&d_output, size * sizeof(float)));

    // Копирование данных с хоста на устройство
    CUDA_CHECK(cudaMemcpy(d_input, input, size * sizeof(float), cudaMemcpyHostToDevice));

    // Настройка конфигурации сетки и блоков
    int threadsPerBlock = 256;
    int blocksPerGrid = (size + threadsPerBlock - 1) / threadsPerBlock;

    // Запуск ядра
    multiplyByTwo<<<blocksPerGrid, threadsPerBlock>>>(d_input, d_output, size);
    CUDA_CHECK(cudaGetLastError()); // Проверка ошибок запуска ядра
    CUDA_CHECK(cudaDeviceSynchronize()); // Ожидание завершения ядра

    // Копирование результата обратно на хост
    CUDA_CHECK(cudaMemcpy(output, d_output, size * sizeof(float), cudaMemcpyDeviceToHost));

    // Освобождение памяти
    CUDA_CHECK(cudaFree(d_input));
    CUDA_CHECK(cudaFree(d_output));
}