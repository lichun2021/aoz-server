package com.camelgames.royalwarserver.world;

public abstract class WorldRoyalEntityProcessor<T extends WorldRoyalEntity> {

    protected abstract T get(long id);

    protected abstract void add(T t);

    protected abstract void update(T t);

    protected abstract void delete(T t);

    protected abstract long getWarId();

    protected abstract int getBattleField();

}
