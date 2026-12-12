package com.camelgames.expeditionwarserver.world;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.world.MapOperation;
import com.camelgames.doomsdayserver.world.MapOperator;

public abstract class ExpeditionMapNodeTroop extends WorldExpeditionEntity {

    private MapOperator<Long, Long> troops;

    public ExpeditionMapNodeTroop(long id, long warId) {
        this.id = id;
        this.warId = warId;
        this.troops = new MapOperator<Long, Long>(new LinkedHashMap<Long, Long>());
    }

    @Override
    protected WorldExpeditionEntity copyTo() {
        ExpeditionMapNodeTroop obj = newInstance(id, warId);
        obj.troops = new MapOperator<Long, Long>(Collections.synchronizedMap(new LinkedHashMap<Long, Long>(troops.get())));
        return obj;
    }

    @Override
    protected void copyFrom(WorldExpeditionEntity entity) {
        ExpeditionMapNodeTroop obj = (ExpeditionMapNodeTroop) entity;
        this.id = entity.id;
        this.warId = entity.warId;
        for (MapOperation op : obj.troops.getOperations()) {
            op.execute(troops);
        }
    }

    abstract protected ExpeditionMapNodeTroop newInstance(long id, long warId);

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
