package com.camelgames.survialwarserver.world;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeBase;
import com.camelgames.survialwarserver.service.SurvivalNodeService;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalWarFlagService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WorldSurvivalWarManager extends WorldSurvivalEntityProcessor<WorldSurvivalWar> {

    private ConcurrentHashMap<Long, WorldSurvivalWar> wars = new ConcurrentHashMap<Long, WorldSurvivalWar>();

    private WorldSurvivalWar getWar(long id, boolean readOnly) {
        WorldSurvivalWar war = WorldSurvivalEntityManager.instance.getEntity(WorldSurvivalWar.class, id, WorldSurvivalEntity.NoWar);
        if (war == null) {
            return null;
        }
        return war.begin(readOnly);
    }

    public WorldSurvivalWar getWarRead(long id) {
        return getWar(id, true);
    }

    public WorldSurvivalWar getWarWrite(long id) {
        return getWar(id, false);
    }

    public WorldSurvivalWar loadWorldWar(long warId) {
        WorldSurvivalWar worldWar = null;
        try {
            SurvivalWar war = SurvivalService.instance.findSurvivalWar(warId);
            if (war != null) {
                worldWar = new WorldSurvivalWar(warId);
                worldWar.create();
                fillData(worldWar);
            }
        } catch (Exception e) {
            LoggerService.error("load war " + warId + "error ", e);
        }
        return worldWar;
    }

    @Override
    public void add(WorldSurvivalWar t) {
        wars.put(t.getId(), t);
    }

    @Override
    public void update(WorldSurvivalWar t) {
        t.getSource().copyFrom(t);
    }

    @Override
    public void delete(WorldSurvivalWar t) {
        wars.remove(t.getId());
    }

    @Override
    public WorldSurvivalWar get(long id) {
        WorldSurvivalWar worldWar = this.wars.get(id);
        if (worldWar == null) {
            worldWar = loadWorldWar(id);
        }
        return worldWar;
    }

    public void fillData(WorldSurvivalWar worldWar) {
        SurvivalWar war = SurvivalService.instance.findSurvivalWar(worldWar.getId());
        worldWar.setStartTime(war.getStartTime());
        worldWar.setEndTime(war.getEndTime());
        worldWar.setStatus(war.getWarStatus());
        worldWar.setWinAllianceId(war.getWinAllianceId());
        worldWar.setBattleServerId(war.getBattleServerId());
        worldWar.setActivityId(war.getActivityId());
        worldWar.setWarTime(war.getWarTime());
        worldWar.setWeekStart(war.getWeekStart());
        worldWar.setMapIdx(war.getMapIdx());
        Map<Long, Long> alliNodeMap = Maps.newHashMap();
        List<Long> nodeIds = Lists.newArrayList();
        List<SurvivalWarNodeBase> infos = SurvivalNodeService.instance.findBaseNodes(war.getId());
        for (SurvivalWarNodeBase info : infos) {
            nodeIds.add(info.getNodeId());
            if (info.isBaseNode()) {
                if (info.getAllianceId() > 0) {
                    alliNodeMap.put(info.getAllianceId(), info.getNodeId());
                }
            }
        }
        worldWar.setAlliNodeMap(alliNodeMap);
        worldWar.setNodeIds(nodeIds);
        List<SurvivalAlliInfo> alliInfos = Lists.newArrayList();
        for (Long allianceId : war.getAlliances()) {
            SurvivalWarFlagAlli alli = SurvivalWarFlagService.instance.findFlagAlli(allianceId, war.getId());
            if (alli != null) {
                worldWar.refreshAlliScore(allianceId, alli.getTotalTerrScore());
            }
            SurvivalAlliInfo info = SurvivalService.instance.findSurvivalAlli(allianceId);
            alliInfos.add(info);
        }
        if (alliInfos.size() > 0) {
            alliInfos.sort(Comparator.comparing(o -> Integer.valueOf(o.getServerId())));
            worldWar.setServerOpenTime(alliInfos.get(Math.min(alliInfos.size() - 1, 2)).getServerOpenTime());
        }
        List<SurvivalWarFlagUser> flagUsers = SurvivalWarFlagService.instance.findFlagUsers(war.getId());
        for (SurvivalWarFlagUser flagUser: flagUsers) {
            worldWar.refreshUserScore(flagUser.getUserId(), flagUser.getTotalScore());
        }
    }

    public void refreshWar(long warId) {
        WorldSurvivalWar worldWar = getWarWrite(warId);
        fillData(worldWar);
        worldWar.update();
    }

    // 更新联盟领地积分
    public void refreshAlliScore(SurvivalWarFlagAlli flagAlli) {
        WorldSurvivalWar worldWar = getWarWrite(flagAlli.getWarId());
        worldWar.refreshAlliScore(flagAlli.getAllianceId(), flagAlli.getTotalTerrScore());
        worldWar.update();
    }

    // 更新玩家个人杀敌积分 鼓舞积分 道具积分
    public void refreshUserScore(SurvivalWarFlagUser flagUser) {
        WorldSurvivalWar war = getWarWrite(flagUser.getWarId());
        war.refreshUserScore(flagUser.getUserId(), flagUser.getTotalScore());
        war.update();
    }

    public static WorldSurvivalWarManager getInstance() {
        return WorldSurvivalEntityManager.instance.getProcessor(WorldSurvivalWar.class, WorldSurvivalEntity.NoWar);
    }

    @Override
    protected long getWarId() {
        return WorldSurvivalEntity.NoWar;
    }

    public boolean isDelaySync(long warId) {
        WorldSurvivalWar war = getWarRead(warId);
        return war != null && war.getStartTime() <= Time.nowLong() && Time.nowLong() <= war.getEndTime();
    }
}
