package com.camelgames.doomsdayserver.battlefield.world;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.world.WorldEntity;
import com.camelgames.doomsdayserver.world.WorldEntityManager;

public abstract class BattleFieldMarchManager<T> extends WorldEntityProcessorProxy {

    public BattleFieldMarchManager(WorldEntityManager worldEntityManager) {
        super(worldEntityManager);
        // TODO Auto-generated constructor stub
    }

    ConcurrentHashMap<Long, BattleFieldMarch> marchingTroopMap = new ConcurrentHashMap<Long, BattleFieldMarch>();

    protected abstract void onUpdate(BattleFieldMarch march);

    protected abstract void onAdd(BattleFieldMarch march);

    protected abstract void onDelete(BattleFieldMarch march);

    @Override
    protected BattleFieldMarch get(long id) {
        return marchingTroopMap.get(id);
    }

    @Override
    protected void add(WorldEntity t) {
        BattleFieldMarch troop = (BattleFieldMarch) t;
        marchingTroopMap.put(troop.getId(), troop);
        syncTroopMessage(troop);
    }

    private void syncTroopMessage(BattleFieldMarch march) {
        if (march.isDeleted()) {
            onDelete(march);
        } else if (march.isCreated()) {
            onAdd(march);
        } else if (march.isUpdated()) {
            onUpdate(march);
        }
    }

    @Override
    protected void update(WorldEntity t) {
        BattleFieldMarch troop = (BattleFieldMarch) t;
        BattleFieldMarch source = troop.getSourceFromProxy();
        source.copyFromByProxy(troop);
        if (troop.isNeedSync()) {
            syncTroopMessage(troop);
        }
    }

    @Override
    protected void delete(WorldEntity t) {
        BattleFieldMarch troop = (BattleFieldMarch) t;
        marchingTroopMap.remove(troop.getId());
        syncTroopMessage(troop);
    }

    private BattleFieldMarch getMarchingTroop(long id, boolean readOnly) {
        BattleFieldMarch troop = worldEntityManager.getEntity(BattleFieldMarch.class, id);
        if (troop == null) {
            return null;
        }
        return troop.beginByTransmit(readOnly);
    }

    public void refreshTroop(BattleUnit troop) {
        BattleFieldMarch marchingTroop = getMarchingTroop(troop.getBattleUnitId(), false);
        marchingTroop.setFrom(troop.getFromNodeId());
        marchingTroop.setTo(troop.getToNodeId());
        List<Integer> formation = troop.createTroopFormation();
        marchingTroop.setFormationData(formation);
        marchingTroop.setMarchTime(troop.getMarchTime());
        marchingTroop.setMarchType(troop.getMarchType());
        marchingTroop.update();

    }

    public BattleFieldMarch getWriteTroop(long id) {
        return getMarchingTroop(id, false);
    }

}
