package dev.behindthescenery.multiengine.modules.multithreading.utils.collections;

public interface SimpleCollection<T> {

    void add(T element);
    T get(int index);
    int size();
}
