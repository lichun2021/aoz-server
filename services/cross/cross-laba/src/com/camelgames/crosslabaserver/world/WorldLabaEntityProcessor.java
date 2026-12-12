package com.camelgames.crosslabaserver.world;

public abstract class WorldLabaEntityProcessor<T extends WorldLabaEntity> {

    protected abstract T get(long id);

    protected abstract void add(T t);

    protected abstract void update(T t);

    protected abstract void delete(T t);

    protected abstract long getWarId();

}
