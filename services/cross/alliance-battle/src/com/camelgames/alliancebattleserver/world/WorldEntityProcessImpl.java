package com.camelgames.alliancebattleserver.world;

import java.util.concurrent.ConcurrentHashMap;

public class WorldEntityProcessImpl<T extends WorldEntity> extends WorldEntityProcessor<T> {
    ConcurrentHashMap<Long, T> entityMap = new ConcurrentHashMap<Long, T>();

    @Override
    protected T get(long id) {
        return entityMap.get(id);
    }

    @Override
    protected void add(T t) {
        

    }

    @Override
    protected void update(T t) {
        // TODO Auto-generated method stub

    }

    @Override
    protected void delete(T t) {
        // TODO Auto-generated method stub

    }

}
