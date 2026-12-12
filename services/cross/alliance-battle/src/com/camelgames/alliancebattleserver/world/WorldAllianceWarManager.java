package com.camelgames.alliancebattleserver.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.google.common.collect.Maps;

public class WorldAllianceWarManager extends WorldEntityProcessor<WorldAllianceWar> {
    public static WorldAllianceWarManager instance;
    ConcurrentHashMap<Long, WorldAllianceWar> warMap = new ConcurrentHashMap<Long, WorldAllianceWar>();
    ConcurrentHashMap<Long, Long> allianceToWarMap = new ConcurrentHashMap<Long, Long>();

    public WorldAllianceWarManager() {
        instance = this;
    }

    @Override
    protected WorldAllianceWar get(long id) {
        return warMap.get(id);
    }

    @Override
    protected void add(WorldAllianceWar war) {
        LoggerService.debug("WorldAllianceWarManager-add warId:{},attackAlliance:{},defenceAlliance:{}", war.getId(), war.getAttackAllianceId(), war.getDefenceAllianceId());
        warMap.put(war.getId(), war);
        allianceToWarMap.put(war.getAttackAllianceId(), war.getId());
        allianceToWarMap.put(war.getDefenceAllianceId(), war.getId());
    }

    @Override
    protected void update(WorldAllianceWar war) {
        warMap.put(war.getId(), war);
    }

    @Override
    protected void delete(WorldAllianceWar war) {
        LoggerService.debug("WorldAllianceWarManager-delete warId:{},attackAlliance:{},defenceAlliance:{}", war.getId(), war.getAttackAllianceId(), war.getDefenceAllianceId());
        warMap.remove(war.getId());
        Long attackAllianceWarId = this.allianceToWarMap.get(war.getAttackAllianceId());
        if (attackAllianceWarId != null && Long.compare(attackAllianceWarId, war.getId()) == 0) {
            allianceToWarMap.remove(war.getAttackAllianceId());
        }
        Long defenceAllianceWarId = this.allianceToWarMap.get(war.getDefenceAllianceId());
        if (defenceAllianceWarId != null && Long.compare(defenceAllianceWarId, war.getId()) == 0) {
            allianceToWarMap.remove(war.getDefenceAllianceId());
        }
    }

    public WorldAllianceWar getAllianceCurrentWar(long allianceId) {
        if (!allianceToWarMap.containsKey(allianceId)) {
            LoggerService.debug("WorldAllianceWarManager-getAllianceCurrentWar:{} is null", allianceId);
            return null;
        } else {
            long warId = allianceToWarMap.get(allianceId);
            return getWarRead(warId);
        }
    }

    public WorldAllianceWar getWarRead(long warId) {
        return getWar(warId, true);
    }

    public WorldAllianceWar getWarWrite(long warId) {
        return getWar(warId, false);
    }

    private WorldAllianceWar getWar(long warId, boolean readOnly) {
        WorldAllianceWar war = WorldEntityManager.instance.getEntity(WorldAllianceWar.class, warId);
        if (war == null) {
            return null;
        }

        return war.begin(readOnly);
    }

    // 找到战场内所有的玩家
    public List<Long> findWatchersInWar(long allianceBattleId) {
        WorldAllianceWar war = getWarRead(allianceBattleId);
        if (war == null) {
            return new ArrayList<Long>();
        }

        return war.getAllWatchers();

    }

    public WorldAllianceWar createWar(WorldAllianceWar war) {
        war.create();
        LoggerService.debug("create world alliance war:" + war.getId());
        return war;
    }

    public void addWarWatcher(long warId, long userId) {
        if (warMap.containsKey(warId)) {
            warMap.get(warId).addWatcherUser(userId);
        }
    }

    public void removeWarWatcher(long currentWarId, long userId) {
        if (warMap.containsKey(currentWarId)) {
            warMap.get(currentWarId).removeWatchUser(userId);
        }

    }

    public Map<Long, WorldAllianceWar> getAllAllianceWar() {
        return Maps.newHashMap(warMap);
    }

    public boolean hasWar() {
        return warMap.size() > 0;
    }

    public void updateWaitingFinish(WorldAllianceWar worldWar) {
        LoggerService.debug("updateWaitingFinish warId:{},context:{},thread:{}", worldWar.getId(), RequestContext.getCurrentContextName(), Thread.currentThread().getName());
        worldWar.setWaitingFinish(true);
        worldWar.update();
    }

}
