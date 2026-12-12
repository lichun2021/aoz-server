package com.camelgames.doomsdayserver.world;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public abstract class MapNodeTroop extends WorldEntity {

    /**
     * key: troopId
     * 
     * value: userId
     */
    private MapOperator<Long, Long> troops;

    public MapNodeTroop(long id) {
        this.id = id;
        this.troops = new MapOperator<Long, Long>(new LinkedHashMap<Long, Long>());
    }

    @Override
    protected WorldEntity copyTo() {
        MapNodeTroop obj = newInstance(id);
        obj.troops = new MapOperator<Long, Long>(Collections.synchronizedMap(new LinkedHashMap<Long, Long>(troops.get())));
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        MapNodeTroop obj = (MapNodeTroop) entity;

        for (MapOperation op : obj.troops.getOperations()) {
            op.execute(troops);
        }
    }

    abstract protected MapNodeTroop newInstance(long id);

    public void add(long troopId, long userId) {
        troops.put(troopId, userId);
    }

    public void remove(long troopId) {
        troops.remove(troopId);
    }

    public boolean contain(long troopId) {
        return troops.getMap().containsKey(troopId);
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public Map<Long, Long> get() {
        return troops.get();
    }

    @Override
    public String toString() {
        try {
            return troops.toString();
        } catch (Exception e) {
            return "error " + e.toString();
        }
    }

}
