package com.camelgames.expeditionwarserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;

public class WorldExpeditionBattleManager extends WorldExpeditionEntityProcessor<ExpeditionBattle> {
    ConcurrentHashMap<Long, ExpeditionBattle> battles = new ConcurrentHashMap<Long, ExpeditionBattle>();

    private long warId;

    public WorldExpeditionBattleManager(long warId) {
        this.warId = warId;
    }

    public ExpeditionBattle getBattle(long id, boolean readOnly) {
        ExpeditionBattle battle = WorldExpeditionEntityManager.instance.getEntity(ExpeditionBattle.class, id, this.warId);
        if (battle == null) {
            return null;
        }
        return battle.begin(readOnly);
    }

    public ExpeditionBattle getBattleRead(long id) {
        return getBattle(id, true);
    }

    public ExpeditionBattle getBattleWrite(long id) {
        return getBattle(id, false);
    }

    @Override
    protected void add(ExpeditionBattle battle) {
        battles.put(battle.getId(), battle);
    }

    @Override
    protected void update(ExpeditionBattle battle) {
        battle.getSource().copyFrom(battle);
    }

    @Override
    protected void delete(ExpeditionBattle battle) {
        battles.remove(battle.getId());
    }

    @Override
    protected ExpeditionBattle get(long id) {
        return battles.get(id);
    }

    // 优化，不走transaction，防止watchbattle修改battle的其它数据， 这里客户端有容错
    public void addWatcher(long battleId, long userId) {
        ExpeditionBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.addWatcher(userId);
        }
    }

    // 优化，不走transaction，防止watchbattle修改battle的其它数据， 这里客户端有容错
    public void removeWatcher(long battleId, long userId) {
        ExpeditionBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.removeWatcher(userId);
        }
    }

    public void setWatchBattleCache(long battleId, RPCWatchBattle.Response watchBattleCache) {
        ExpeditionBattle battle = battles.get(battleId);
        if (battle != null) {
            battle.setWatchBattleCache(watchBattleCache);
        }
    }

    public RPCWatchBattle.Response getWatchBattleCache(long battleId) {
        ExpeditionBattle battle = battles.get(battleId);
        if (battle != null) {
            return battle.getWatchBattleCache();
        } else {
            return null;
        }
    }

    public static WorldExpeditionBattleManager getInstance(long warId) {
        return WorldExpeditionEntityManager.instance.getProcessor(ExpeditionBattle.class, warId);
    }

    @Override
    protected long getWarId() {
        return warId;
    }

}
