package dev.behindthescenery.multiengine.modules.multithreading.utils.collections;

import java.util.Collection;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;


public class SimpleArray<T> implements Iterable<T>, SimpleCollection<T> {
    protected T[] currentArray;
    protected int elementCount;

    public SimpleArray() {
        this(0);
    }

    /**
     * Конструктор с указанием начальной ёмкости.
     *
     * @param capacity начальная ёмкость массива
     * @throws IllegalArgumentException если capacity < 0
     */
    @SuppressWarnings("unchecked")
    public SimpleArray(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative: " + capacity);
        }
        this.currentArray = (T[]) new Object[capacity];
        this.elementCount = 0;
    }

    /**
     * Конструктор, создающий коллекцию на основе переданной коллекции.
     *
     * @param collection коллекция для инициализации
     * @throws NullPointerException если collection равна null
     */
    public SimpleArray(Collection<? extends T> collection) {
        Objects.requireNonNull(collection, "Collection cannot be null");
        this.currentArray = (T[]) collection.toArray();
        this.elementCount = collection.size();
    }

    @SuppressWarnings("unchecked")
    public SimpleArray(SimpleArray<? extends T> simpleArray) {
        Objects.requireNonNull(simpleArray, "SimpleArray cannot be null");
        this.elementCount = simpleArray.elementCount;
        this.currentArray = (T[]) new Object[simpleArray.elementCount];
        System.arraycopy(simpleArray.currentArray, 0, this.currentArray, 0, simpleArray.elementCount);
    }

    public SimpleArray<T> copy() {
        return new SimpleArray<>(this);
    }

    /**
     * Добавляет элемент в конец коллекции.
     * Если массив заполнен, его размер увеличивается.
     *
     * @param element элемент для добавления
     * @return true, если элемент успешно добавлен
     */
    public void add(T element) {
        ensureCapacity(elementCount + 1);
        currentArray[elementCount++] = element;
    }

    /**
     * Удаляет элемент по указанному индексу, сдвигая последующие элементы.
     *
     * @param index индекс удаляемого элемента
     * @throws IndexOutOfBoundsException если индекс вне допустимого диапазона
     */
    public void remove(int index) {
        checkIndex(index);
        // Сдвигаем элементы влево, чтобы заполнить "дыру"
        System.arraycopy(currentArray, index + 1, currentArray, index, elementCount - index - 1);
        currentArray[--elementCount] = null; // Очищаем последний элемент
    }

    /**
     * Возвращает элемент по указанному индексу.
     *
     * @param index индекс элемента
     * @return элемент по указанному индексу
     * @throws IndexOutOfBoundsException если индекс вне допустимого диапазона
     */
    public T get(int index) {
        checkIndex(index);
        return currentArray[index];
    }

    /**
     * Возвращает текущее количество элементов в коллекции.
     *
     * @return количество элементов
     */
    public int size() {
        return elementCount;
    }

    /**
     * Проверяет, пуста ли коллекция.
     *
     * @return true, если коллекция пуста
     */
    public boolean isEmpty() {
        return elementCount == 0;
    }

    /**
     * Увеличивает ёмкость массива, если текущая недостаточна.
     *
     * @param minCapacity минимально необходимая ёмкость
     */
    @SuppressWarnings("unchecked")
    protected void ensureCapacity(int minCapacity) {
        if (minCapacity > currentArray.length) {
            // Увеличиваем размер массива в 1.5 раза или до minCapacity
            int newCapacity = Math.max(minCapacity, currentArray.length + (currentArray.length >> 1));
            T[] newArray = (T[]) new Object[newCapacity];
            System.arraycopy(currentArray, 0, newArray, 0, elementCount);
            currentArray = newArray;
        }
    }

    /**
     * Проверяет, что индекс находится в допустимом диапазоне.
     *
     * @param index индекс для проверки
     * @throws IndexOutOfBoundsException если индекс вне диапазона [0, elementCount)
     */
    protected void checkIndex(int index) {
        if (index < 0 || index >= elementCount) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + elementCount);
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new SimpleArrayIterator();
    }

    /**
     * Внутренний класс итератора для перебора элементов коллекции.
     */
    private class SimpleArrayIterator implements Iterator<T> {
        private int cursor;
        private int lastReturned = -1;

        /**
         * Проверяет, есть ли следующий элемент в коллекции.
         *
         * @return true, если есть следующий элемент
         */
        @Override
        public boolean hasNext() {
            return cursor < elementCount;
        }

        /**
         * Возвращает следующий элемент коллекции.
         *
         * @return следующий элемент
         * @throws NoSuchElementException если больше нет элементов
         */
        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            lastReturned = cursor;
            return currentArray[cursor++];
        }

        /**
         * Удаляет последний возвращённый элемент из коллекции.
         *
         * @throws IllegalStateException если метод next() не был вызван перед remove()
         */
        @Override
        public void remove() {
            if (lastReturned < 0) {
                throw new IllegalStateException("Next must be called before remove");
            }
            SimpleArray.this.remove(lastReturned);
            cursor--;
            lastReturned = -1;
        }
    }
}
