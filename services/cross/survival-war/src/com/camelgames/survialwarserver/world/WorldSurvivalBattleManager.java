package com.camelgames.survialwarserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;

public class WorldSurvivalBattleManager extends WorldSurvivalEntityProcessor<SurvivalBattle> {
    ConcurrentHashMap<Long, SurvivalBattle> battles = new ConcurrentHashMap<Long, SurvivalBattle>();

    private long warId;

    public WorldSurvivalBattleManager(long warId) {
        this.warId = warId;
    }

    public SurvivalBattle getBattle(long id, boolean readOnly) {
        SurvivalBattle battle = WorldSurvivalEntityManager.instance.getEntity(SurvivalBattle.class, id, this.warId);
        if (battle == null) {
            return null;
        }
        return battle.begin(readOnly);
    }

    public SurvivalBattle getBattleRead(long id) {
        return getBattle(id, true);
    }

    public SurvivalBattle getBattleWrite(long id) {
        return getBattle(id, false);
    }

    @Override
    protected void add(SurvivalBattle battle) {
        battles.put(battle.getId(), battle);
    }

    @Override
    protected void update(SurvivalBattle battle) {
        battle.getSource().copyFrom(battle);
    }

    @Override
    protected void delete(SurvivalBattle battle) {
        battles.remove(battle.getId());
    }

    @Override
    protected SurvivalBattle get(long id) {
        return battles.get(id);
    }

    // 优化，不走transaction，防止watchbattle修改battle的其它数据， 这里客户端有容错
    public void addWatcher(long battleId, long userId) {
        SurvivalBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.addWatcher(userId);
        }
    }

    // 优化，不走transaction，防止watchbattle修改battle的其它数据， 这里客户端有容错
    public void removeWatcher(long battleId, long userId) {
        SurvivalBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.removeWatcher(userId);
        }
    }

    public void setWatchBattleCache(long battleId, RPCWatchBattle.Response watchBattleCache) {
        SurvivalBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.setWatchBattleCache(watchBattleCache);
        }
    }

    public RPCWatchBattle.Response getWatchBattleCache(long battleId) {
        SurvivalBattle battle = battles.get(battleId);
        if (battle != null) {
            return battle.getWatchBattleCache();
        } else {
            return null;
        }
    }

    public static WorldSurvivalBattleManager getInstance(long warId) {
        return WorldSurvivalEntityManager.instance.getProcessor(SurvivalBattle.class, warId);
    }

    @Override
    protected long getWarId() {
        return warId;
    }

}
