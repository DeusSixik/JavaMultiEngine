package dev.behindthescenery.multiengine.modules.multithreading.test;

import java.util.concurrent.atomic.AtomicReferenceArray;

public class FixedSizeCasTest<T> {
    private final AtomicReferenceArray<T> referenceArray;

    public FixedSizeCasTest(int size) {
        this.referenceArray = new AtomicReferenceArray<>(size);
    }

    public boolean add(T element, int index) {
        if (element == null) {
            throw new NullPointerException("Element cannot be null");
        }
        if (index < 0 || index >= referenceArray.length()) {
            throw new IndexOutOfBoundsException("Index: " + index);
        }
        return referenceArray.compareAndSet(index, null, element);
    }
}