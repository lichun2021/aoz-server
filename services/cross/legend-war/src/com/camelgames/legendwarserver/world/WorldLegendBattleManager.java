package com.camelgames.legendwarserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;

public class WorldLegendBattleManager extends WorldLegendEntityProcessor<LegendBattle> {
    ConcurrentHashMap<Long, LegendBattle> battles = new ConcurrentHashMap<Long, LegendBattle>();

    private long warId;

    public WorldLegendBattleManager(long warId) {
        this.warId = warId;
    }

    public LegendBattle getBattle(long id, boolean readOnly) {
        LegendBattle battle = WorldLegendEntityManager.instance.getEntity(LegendBattle.class, id, this.warId);
        if (battle == null) {
            return null;
        }
        return battle.begin(readOnly);
    }

    public LegendBattle getBattleRead(long id) {
        return getBattle(id, true);
    }

    public LegendBattle getBattleWrite(long id) {
        return getBattle(id, false);
    }

    @Override
    protected void add(LegendBattle battle) {
        battles.put(battle.getId(), battle);
    }

    @Override
    protected void update(LegendBattle battle) {
        battle.getSource().copyFrom(battle);
    }

    @Override
    protected void delete(LegendBattle battle) {
        battles.remove(battle.getId());
    }

    @Override
    protected LegendBattle get(long id) {
        return battles.get(id);
    }

    // 优化，不走transaction，防止watchbattle修改battle的其它数据， 这里客户端有容错
    public void addWatcher(long battleId, long userId) {
        LegendBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.addWatcher(userId);
        }
    }

    // 优化，不走transaction，防止watchbattle修改battle的其它数据， 这里客户端有容错
    public void removeWatcher(long battleId, long userId) {
        LegendBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.removeWatcher(userId);
        }
    }

    public void setWatchBattleCache(long battleId, RPCWatchBattle.Response watchBattleCache) {
        LegendBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.setWatchBattleCache(watchBattleCache);
        }
    }

    public RPCWatchBattle.Response getWatchBattleCache(long battleId) {
        LegendBattle battle = battles.get(battleId);
        if (battle != null) {
            return battle.getWatchBattleCache();
        } else {
            return null;
        }
    }

    public static WorldLegendBattleManager getInstance(long warId) {
        return WorldLegendEntityManager.instance.getProcessor(LegendBattle.class, warId);
    }

    @Override
    protected long getWarId() {
        return warId;
    }

}
