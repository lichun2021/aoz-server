package com.camelgames.storage;

public class ValueHolder<T> {
    T value;

    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = value;
    }
}
