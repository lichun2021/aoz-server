package com.camelgames.survialwarserver.world;

public abstract class WorldSurvivalEntityProcessor<T extends WorldSurvivalEntity> {
    protected abstract T get(long id);

    protected abstract void add(T t);

    protected abstract void update(T t);

    protected abstract void delete(T t);

    protected abstract long getWarId();
}
