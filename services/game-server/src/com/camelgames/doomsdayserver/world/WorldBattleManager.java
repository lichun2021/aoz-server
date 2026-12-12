package com.camelgames.doomsdayserver.world;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWatchBattle;

public class WorldBattleManager extends WorldEntityProcessor<Battle> {
    ConcurrentHashMap<Long, Battle> battles = new ConcurrentHashMap<Long, Battle>();

    Battle getBattle(long id, boolean readOnly) {
        Battle battle = WorldEntityManager.instance.getEntity(Battle.class, id);
        if (battle == null) {
            return null;
        }
        return battle.begin(readOnly);
    }

    public Battle getBattleRead(long id) {
        return getBattle(id, true);
    }

    public Battle getBattleWrite(long id) {
        return getBattle(id, false);
    }

    @Override
    protected void add(Battle battle) {
        battles.put(battle.getId(), battle);
    }

    @Override
    protected void update(Battle battle) {
        battle.getSource().copyFrom(battle);
    }

    @Override
    protected void delete(Battle battle) {
        battles.remove(battle.getId());
    }

    @Override
    protected Battle get(long id) {
        return battles.get(id);
    }

    // 优化，不走transaction，防止watchbattle修改battle的其它数据， 这里客户端有容错
    public void addWatcher(long battleId, long userId) {
        Battle battle = battles.get(battleId);
        if (battle != null) {
            battle.addWatcher(userId);
        }
    }

    // 优化，不走transaction，防止watchbattle修改battle的其它数据， 这里客户端有容错
    public void removeWatcher(long battleId, long userId) {
        Battle battle = battles.get(battleId);
        if (battle != null) {
            battle.removeWatcher(userId);
        }
    }

    public void setWatchBattleCache(long battleId, RPCWatchBattle.Response watchBattleCache) {
        Battle battle = battles.get(battleId);
        if (battle != null) {
            battle.setWatchBattleCache(watchBattleCache);
        }
    }

    public RPCWatchBattle.Response getWatchBattleCache(long battleId) {
        Battle battle = battles.get(battleId);
        if (battle != null) {
            return battle.getWatchBattleCache();
        } else {
            return null;
        }
    }

    public static WorldBattleManager getInstance() {
        return WorldEntityManager.instance.getProcessor(Battle.class);
    }
}
