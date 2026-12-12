package com.camelgames.doomsdayserver.battlefield.world;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldEntity;
import com.camelgames.doomsdayserver.world.WorldEntityManager;

public abstract class BattlefieldNodeBattleManager<T> extends WorldEntityProcessorProxy {

    public BattlefieldNodeBattleManager(WorldEntityManager worldEntityManager) {
        super(worldEntityManager);
        // TODO Auto-generated constructor stub
    }

    ConcurrentMap<Long, BattlefieldNodeBattle> battleMap = new ConcurrentHashMap<Long, BattlefieldNodeBattle>();

    protected abstract void onAdd(BattlefieldNodeBattle battle);

    
    
    public BattlefieldNodeBattle getBattleWrite(long battleId) {
        return getBattle(battleId, false);
    }

    public BattlefieldNodeBattle getBattleRead(long battleId) {
        return getBattle(battleId, true);
    }

    BattlefieldNodeBattle getBattle(long battleId, boolean readOnly) {
        BattlefieldNodeBattle battle = worldEntityManager.getEntity(BattlefieldNodeBattle.class, battleId);
        if (battle == null) {
            return null;
        }
        return battle.beginByTransmit(readOnly);
    }

    @Override
    protected BattlefieldNodeBattle get(long id) {
        return battleMap.get(id);
    }

    @Override
    protected void add(WorldEntity t) {
        BattlefieldNodeBattle battle = (BattlefieldNodeBattle) t;
        LoggerService.debug("start battle:{}", battle.getId());
        battleMap.put(battle.getId(), battle);
        onAdd(battle);

    }

    @Override
    protected void update(WorldEntity t) {
        BattlefieldNodeBattle battle = (BattlefieldNodeBattle) t;
        battleMap.put(battle.getId(), battle);

    }

    @Override
    protected void delete(WorldEntity t) {
        BattlefieldNodeBattle battle = (BattlefieldNodeBattle) t;
        BattlefieldNodeBattle removedBattle = battleMap.remove(battle.getId());
        LoggerService.debug("BattlefieldNodeBattleManager battleId={} null={}", battle.getId(), removedBattle == null);
    }
    
    public List<Long> getBattleByWarId(long warId) {
        List<Long> retList = new ArrayList<Long>();
        for (BattlefieldNodeBattle battle : battleMap.values()) {
            if (BattleFieldMapNode.toWarId(battle.getNodeId()) == warId) {
                retList.add(battle.getId());
            }
        }
        return retList;
    }

}
