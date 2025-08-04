package dev.behindthescenery.multiengine.modules.multithreading.utils.collections;

import dev.behindthescenery.multiengine.modules.multithreading.utils.CustomSemaphore;

public class SemaphoreArray<T> implements SimpleCollection<T>{

    private final SimpleCollection<T> refArray;
    private final CustomSemaphore semaphore;

    public SemaphoreArray(SimpleCollection<T> refArray, int threadCount) {
        this.refArray = refArray;
        this.semaphore = new CustomSemaphore(threadCount);
    }

    @Override
    public void add(T element) {
        semaphore.takeWait();
        try {
            refArray.add(element);
        } finally {
            semaphore.resolve();
        }

    }

    @Override
    public T get(int index) {
        return refArray.get(index);
    }

    @Override
    public int size() {
        return refArray.size();
    }
}
