package dev.behindthescenery.multiengine.modules.multithreading.utils.collections;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.concurrent.atomic.AtomicStampedReference;

public class CasABASafaArray<T> implements SimpleCollection<T> {

    private final AtomicStampedReference<AtomicReferenceArray<T>> arrayRef;
    private final AtomicInteger size;

    public CasABASafaArray() {
        this(0);
    }

    public CasABASafaArray(int initialSize) {
        if (initialSize < 0) {
            throw new IllegalArgumentException("Initial size cannot be negative: " + initialSize);
        }
        this.arrayRef = new AtomicStampedReference<>(new AtomicReferenceArray<>(initialSize), 0);
        this.size = new AtomicInteger(0);
    }

    public void add(T element) {
        if (element == null) {
            throw new NullPointerException("Element cannot be null");
        }

        while (true) {
            int[] stampHolder = new int[1];
            AtomicReferenceArray<T> currentArray = arrayRef.get(stampHolder);
            int currentStamp = stampHolder[0];
            int currentSize = size.get();
            int arrayLength = currentArray.length();

            if (currentSize >= arrayLength) {
                int newSize = arrayLength == 0 ? 4 : arrayLength * 2;
                AtomicReferenceArray<T> newArray = new AtomicReferenceArray<>(newSize);
                for (int i = 0; i < arrayLength; i++) {
                    newArray.lazySet(i, currentArray.get(i));
                }
                if (arrayRef.compareAndSet(currentArray, newArray, currentStamp, currentStamp + 1)) {
                    continue;
                }
            } else {
                if (size.compareAndSet(currentSize, currentSize + 1)) {
                    currentArray.lazySet(currentSize, element);
                    return;
                }
            }
        }
    }

    public int size() {
        return size.get();
    }

    public T get(int index) {
        if (index < 0 || index >= size()) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size());
        }
        return arrayRef.getReference().get(index);
    }
}
