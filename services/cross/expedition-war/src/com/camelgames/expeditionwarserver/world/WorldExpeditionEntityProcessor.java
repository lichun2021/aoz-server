package com.camelgames.expeditionwarserver.world;

public abstract class WorldExpeditionEntityProcessor<T extends WorldExpeditionEntity> {

    protected abstract T get(long id);

    protected abstract void add(T t);

    protected abstract void update(T t);

    protected abstract void delete(T t);

    protected abstract long getWarId();

}
