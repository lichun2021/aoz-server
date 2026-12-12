package com.camelgames.legendwarserver.world;

public abstract class WorldLegendEntityProcessor<T extends WorldLegendEntity> {

    protected abstract T get(long id);

    protected abstract void add(T t);

    protected abstract void update(T t);

    protected abstract void delete(T t);

    protected abstract long getWarId();

}
