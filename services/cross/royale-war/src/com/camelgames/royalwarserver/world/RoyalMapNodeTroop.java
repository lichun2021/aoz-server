package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.world.MapOperation;
import com.camelgames.doomsdayserver.world.MapOperator;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public abstract class RoyalMapNodeTroop extends WorldRoyalEntity{
    private MapOperator<Long, Long> troops;

    public RoyalMapNodeTroop(long id, long warId, int battleField) {
        this.id = id;
        this.warId = warId;
        this.battleField = battleField;
        this.troops = new MapOperator<Long, Long>(new LinkedHashMap<Long, Long>());
    }

    @Override
    protected WorldRoyalEntity copyTo() {
        RoyalMapNodeTroop obj = newInstance(id, warId, battleField);
        obj.troops = new MapOperator<Long, Long>(Collections.synchronizedMap(new LinkedHashMap<Long, Long>(troops.get())));
        return obj;
    }

    @Override
    protected void copyFrom(WorldRoyalEntity entity) {
        RoyalMapNodeTroop obj = (RoyalMapNodeTroop) entity;
        this.id = entity.id;
        this.warId = entity.warId;
        this.battleField = entity.battleField;
        for (MapOperation op : obj.troops.getOperations()) {
            op.execute(troops);
        }
    }

    abstract protected RoyalMapNodeTroop newInstance(long id, long warId, int battleField);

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
}
