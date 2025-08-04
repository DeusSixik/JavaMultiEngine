package dev.behindthescenery.multiengine.modules.multithreading.utils.collections;

import java.util.Collection;
import java.util.Iterator;

public class SynchronizedSimpleArray<T> extends SimpleArray<T> {

    public SynchronizedSimpleArray() {
        super();
    }

    public SynchronizedSimpleArray(int capacity) {
        super(capacity);
    }

    public SynchronizedSimpleArray(Collection<? extends T> collection) {
        super(collection);
    }

    public SynchronizedSimpleArray(SimpleArray<? extends T> simpleArray) {
        super(simpleArray);
    }


    @Override
    public synchronized void add(T element) {
        super.add(element);
    }

    @Override
    public synchronized void remove(int index) {
        super.remove(index);
    }

    @Override
    public synchronized T get(int index) {
        return super.get(index);
    }

    @Override
    public synchronized int size() {
        return super.size();
    }

    @Override
    public synchronized boolean isEmpty() {
        return super.isEmpty();
    }

    @Override
    public synchronized Iterator<T> iterator() {
        return super.iterator();
    }

    @Override
    public synchronized SimpleArray<T> copy() {
        return super.copy();
    }
}
