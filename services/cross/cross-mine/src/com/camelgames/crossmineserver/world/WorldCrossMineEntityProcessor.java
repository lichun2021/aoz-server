package com.camelgames.crossmineserver.world;

public abstract class WorldCrossMineEntityProcessor<T extends WorldCrossMineEntity> {

    protected abstract T get(long id);

    protected abstract void add(T t);

    protected abstract void update(T t);

    protected abstract void delete(T t);
}
