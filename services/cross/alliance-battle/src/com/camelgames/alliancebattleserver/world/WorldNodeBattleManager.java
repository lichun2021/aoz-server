package com.camelgames.alliancebattleserver.world;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.ViewService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle.Response;

public class WorldNodeBattleManager extends WorldEntityProcessor<NodeBattle> {
    public static WorldNodeBattleManager instance = new WorldNodeBattleManager();
    ConcurrentMap<Long, NodeBattle> battleMap = new ConcurrentHashMap<Long, NodeBattle>();

    public void submitDeleteBattle(NodeBattle battle) {
        if (battle != null) {
            long battleId = battle.getId();
            battle.delete();

            AllianceWarBattleWatcher watcher = AllianceWarBattleWatcherManager.instance.getBattleWatcherWrite(battleId);
            if (watcher != null) {
                watcher.delete();
            } else {
                LoggerService.debug("submitDeleteBattle error no watchers nodeId:{},battleId:{}", battle.getNodeId(), battle.getId());
            }
        }
    }

    public NodeBattle getBattleWrite(long battleId) {
        return getBattle(battleId, false);
    }

    public NodeBattle getBattleRead(long battleId) {
        return getBattle(battleId, true);
    }

    NodeBattle getBattle(long battleId, boolean readOnly) {
        NodeBattle battle = WorldEntityManager.instance.getEntity(NodeBattle.class, battleId);
        if (battle == null) {
            return null;
        }
        return battle.begin(readOnly);
    }

    @Override
    protected NodeBattle get(long id) {
        return battleMap.get(id);
    }

    @Override
    protected void add(NodeBattle battle) {
        LoggerService.trace("start battle:{}", battle.getId());
        battleMap.put(battle.getId(), battle);
        WorldMessageManager.instance.sendUpdateData(ViewService.instance.createAlliBattleData(battle.getNodeId(), battle), AllianceWarMapNode.toWarId(battle.getNodeId()));
    }

    @Override
    protected void update(NodeBattle battle) {
        battleMap.put(battle.getId(), battle);

    }

    @Override
    protected void delete(NodeBattle battle) {
        battleMap.remove(battle.getId());
    }

    public Response getWatchBattleCache(long id) {
        NodeBattle battle = battleMap.get(id);
        if (battle != null) {
            return battle.watchBattleCache;
        } else {
            return null;
        }
    }

    public void setWatchBattleCache(Long battleId, RPCWatchAlliBattle.Response watchBattleCache) {
        NodeBattle battle = battleMap.get(battleId);
        if (battle != null) {
            LoggerService.trace("set watch battle cach:{}", battleId);
            battle.setWatchBattleCache(watchBattleCache);
        }
    }

}
