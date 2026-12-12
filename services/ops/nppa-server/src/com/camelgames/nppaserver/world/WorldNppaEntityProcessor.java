package com.camelgames.nppaserver.world;

public abstract class WorldNppaEntityProcessor<T extends WorldNppaEntity> {

    protected abstract T get(long id);

    protected abstract void add(T t);

    protected abstract void update(T t);

    protected abstract void delete(T t);

    protected abstract long getWarId();

}
