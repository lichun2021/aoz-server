package com.camelgames.doomsdayserver.battlefield.world;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.world.MapOperation;
import com.camelgames.doomsdayserver.world.MapOperator;
import com.camelgames.doomsdayserver.world.WorldEntity;

public class BattleFieldNodeBattleWatcher extends BattleFieldWorldEntity {

    private MapOperator<Long, Long> wachers;

    public BattleFieldNodeBattleWatcher(long id) {
        this.id = id;
        this.wachers = new MapOperator<Long, Long>(new ConcurrentHashMap<Long, Long>());
    }

    @Override
    protected WorldEntity copyTo() {
        BattleFieldNodeBattleWatcher obj = newInstance(id);
        obj.wachers = new MapOperator<Long, Long>(new ConcurrentHashMap<Long, Long>(wachers.get()));
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        BattleFieldNodeBattleWatcher obj = (BattleFieldNodeBattleWatcher) entity;
        for (MapOperation op : obj.wachers.getOperations()) {
            op.execute(wachers);
        }
    }

    protected BattleFieldNodeBattleWatcher newInstance(long id) {
        return new BattleFieldNodeBattleWatcher(id);
    }

    public void add(long userId) {
        wachers.put(userId, 1L);
    }

    public void remove(long userId) {
        wachers.remove(userId);
    }

    public boolean contain(long userId) {
        return wachers.getMap().containsKey(userId);
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public Map<Long, Long> get() {
        return wachers.get();
    }

}
