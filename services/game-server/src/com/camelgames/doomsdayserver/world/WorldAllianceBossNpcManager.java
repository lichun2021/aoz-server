package com.camelgames.doomsdayserver.world;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;

public class WorldAllianceBossNpcManager extends WorldEntityProcessor<WorldAllianceBossNpc> {

    Map<Long, WorldAllianceBossNpc> npcMap = new ConcurrentHashMap<Long, WorldAllianceBossNpc>();

    @Override
    protected WorldAllianceBossNpc get(long id) {
        return npcMap.get(id);
    }

    @Override
    protected void add(WorldAllianceBossNpc t) {
        npcMap.put(t.getId(), t);
    }

    @Override
    protected void update(WorldAllianceBossNpc t) {
        npcMap.put(t.getId(), t);

    }

    @Override
    protected void delete(WorldAllianceBossNpc t) {
        npcMap.remove(t.getId());
    }

    public WorldAllianceBossNpc getAllianceBossNcp(long id, boolean readOnly) {
        WorldAllianceBossNpc burning = WorldEntityManager.instance.getEntity(WorldAllianceBossNpc.class, id);
        if (burning == null) {
            return null;
        }
        return burning.begin(readOnly);
    }

    public void deleteBossNpc(WorldAllianceBossNpc bossInfo) {
        bossInfo.delete();
    }

    public void deleteBossNpc(long id) {
        WorldAllianceBossNpc npc = getAllianceBossNcp(id, false);
        if (npc != null) {
            deleteBossNpc(npc);
        }
    }

    public void syncInfo(AllianceBossNpcInfo npcInfo) {
        WorldAllianceBossNpc bossNpc = getAllianceBossNcp(npcInfo.getId(), false);
        if (bossNpc == null) {
            bossNpc = new WorldAllianceBossNpc(npcInfo);
            bossNpc.create();
        } else {
            bossNpc.updateByInfo(npcInfo);
            bossNpc.update();
        }
    }

    public static WorldAllianceBossNpcManager getInstance() {
        return WorldEntityManager.instance.getProcessor(WorldAllianceBossNpc.class);
    }
}
