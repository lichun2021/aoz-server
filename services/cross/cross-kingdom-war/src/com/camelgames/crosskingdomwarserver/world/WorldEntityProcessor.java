package com.camelgames.crosskingdomwarserver.world;

public abstract class WorldEntityProcessor<T extends WorldEntity> {

    protected abstract T get(long id);

    protected abstract void add(T t);

    protected abstract void update(T t);

    protected abstract void delete(T t);

}
