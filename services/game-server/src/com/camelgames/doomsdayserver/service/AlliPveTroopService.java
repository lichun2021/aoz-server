package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AlliRaidNpcAiType;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldTroopType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveBattleReport;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveBattleReportResult;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveNpcTroopExtra;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.configs.AllianceRaidTroopConf;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.BattleFieldNodeConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSyncAlliBattle;
import com.camelgames.doomsdayserver.raid.AlliancePveWarService;
import com.camelgames.doomsdayserver.raid.BattleFieldViewService;
import com.camelgames.doomsdayserver.raid.battlelogic.AlliPveBattleLogic;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveNpcMoveEvent;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.WorldAllianceRaid;
import com.camelgames.doomsdayserver.world.WorldAllianceRaidManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;

public class AlliPveTroopService {
    public static AlliPveTroopService instance;
    protected GameStorageManager storageManager;

    public AlliPveTroopService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public AlliPveTroopInfo getAlliPveTroopByUser(long userId) {
        List<AlliPveTroopInfo> list = storageManager.query(AlliPveTroopInfo.class, userId);
        if (list.size() > 0) {
            if (list.size() != 1) {
                StringBuilder sb = new StringBuilder();
                for (AlliPveTroopInfo tr : list) {
                    sb.append("tr:").append(tr.getId()).append(",warId:").append(tr.getWarId()).append(",");
                }

                LoggerService.debug("error getAlliPveTroop many troop userId:{},size:{},detail:{}", userId, list.size(), sb.toString());
            }
            return list.get(0);
        } else {
            return null;
        }
    }

    public AlliPveTroopInfo getAlliPveTroop(long troopId) {
        return storageManager.get(AlliPveTroopInfo.class, troopId);
    }

    public void update(BattleUnit troop) {
        storageManager.update(troop);
        syncUpdateView(troop);

    }

    protected void syncUpdateView(BattleUnit troop) {
        if (troop.getUserId() == UserInfo.NPC_USER) {
            return;
        }
        RequestContext.getAlliBattleUpdateUserData(troop.getUserId()).usertroops = BattleFieldViewService.instance.createUserTroopView((AlliPveTroopInfo) troop);
    }

    public Map<Long, AlliPveTroopInfo> getCurrentWarTroopMapRead(long warId) {
        List<AlliPveTroopInfo> troops = getCurrentWarTroops(warId);
        Map<Long, AlliPveTroopInfo> retMap = new HashMap<Long, AlliPveTroopInfo>();
        for (AlliPveTroopInfo tr : troops) {
            retMap.put(tr.getId(), tr);
        }
        return retMap;
    }

    public Map<Long, AlliPveTroopInfo> getCurrentWarTroopMapWrite(long warId) {
        List<AlliPveTroopInfo> troops = getCurrentWarTroops(warId);
        Map<Long, AlliPveTroopInfo> retMap = new HashMap<Long, AlliPveTroopInfo>();
        for (AlliPveTroopInfo tr : troops) {
            retMap.put(tr.getId(), getAlliPveTroop(tr.getId()));
        }
        return retMap;
    }

    public List<BattleUnit> getMarchTroopsReadByWarId(long warId) {
        List<AlliPveTroopInfo> allTroops = getCurrentWarTroops(warId);
        long nowLong = Time.nowLong();
        List<BattleUnit> retList = new ArrayList<BattleUnit>();
        for (AlliPveTroopInfo tr : allTroops) {
            if (tr.getStatus() == TroopStatus.marching && tr.getEndMarchTime() > nowLong) {
                retList.add(tr);
            }
        }
        return retList;
    }
    
    public List<AlliPveTroopInfo> getReadTroopListByIds(List<Long> troops){
        if(troops == null || troops.size() == 0 ) {
            return new ArrayList<AlliPveTroopInfo>();
        }
        String sql = "select * from " + AlliPveTroopInfo.EntryTableName + " where id in (" + StringUtils.join(troops, ",") + ")";
        List<AlliPveTroopInfo> list = storageManager.getDbTool().queryList(sql, AlliPveTroopInfo.class, new Object[0]);
        return list;
    }
    

    private List<AlliPveTroopInfo> getCurrentWarTroops(long warId) {
        String sql = "select * from " + AlliPveTroopInfo.EntryTableName + " where war_id = ?";
        return storageManager.getMysqlStorageProvider().getDbTool().queryList(sql, AlliPveTroopInfo.class, new Object[] { warId });
    }

    public AlliPveBattleReportResult getReportResult(long id) {
        return storageManager.get(AlliPveBattleReportResult.class, id);
    }

    public List<AlliPveNpcTroopExtra> getNpcExtraList(long warId) {
        return storageManager.query(AlliPveNpcTroopExtra.class, warId);
    }

    public Map<Long, AlliPveNpcTroopExtra> getNpcExtraMap(long warId) {
        List<AlliPveNpcTroopExtra> extraList = getNpcExtraList(warId);
        Map<Long, AlliPveNpcTroopExtra> extraMap = new HashMap<Long, AlliPveNpcTroopExtra>();
        for (AlliPveNpcTroopExtra extra : extraList) {
            extraMap.put(extra.getId(), extra);
        }
        return extraMap;
    }

    public void deleteNpcExtra(AlliPveNpcTroopExtra extra) {
        storageManager.delete(extra);

    }

    public void deleteTroop(AlliPveTroopInfo pveTroop) {
        storageManager.delete(pveTroop);

    }

    public AlliPveTroopInfo createNpcTroop(WorldAllianceRaid alliWar, int troopConfId, AllianceWarNodeConf nodeConf, long nextMoveTime) {
        AlliPveTroopInfo npcTroop = new AlliPveTroopInfo();
        npcTroop.setEndMarchTime(0);
        long nodeId = BattleFieldMapNode.toId(alliWar.getId(), nodeConf.getId(), alliWar.getMapIndex());
        npcTroop.setFromNodeId(nodeId);
        npcTroop.setToNodeId(nodeId);
        npcTroop.setMarchType(MarchType.move);
        npcTroop.setRetreat(false);
        AllianceRaidTroopConf troopConf = BattleFieldNodeConfManager.instance.getRaidTroopById(troopConfId);
        Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(troopConf.npcList);
        // 将npc的monster的count改成hp
        for (Integer key : soldierMap.keySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(key);
            if (conf.isMonster()) {
                soldierMap.put(key, (int) conf.getHp());
            }
        }
        npcTroop.setUserId(UserInfo.NPC_USER);
        npcTroop.setSoldiers(soldierMap);
        npcTroop.setFighterId(0);
        npcTroop.setStartMarchTime(0);
        npcTroop.setTroopStatus(TroopStatus.stay);
        npcTroop.setValid(true);
        npcTroop.setWarId(alliWar.getId());
        npcTroop.setTroopType(BattleFieldTroopType.pve_npc);
        storageManager.create(npcTroop);

        AlliPveNpcTroopExtra extra = new AlliPveNpcTroopExtra();
        extra.setId(npcTroop.getId());
        extra.setConfId(troopConfId);
        extra.setNextMoveTime(nextMoveTime);
        extra.setPveWarId(alliWar.getId());
        if (troopConf.getAiType() == AlliRaidNpcAiType.shortest_path.id()) {
            List<Integer> paths = BattleFieldNodeConfManager.instance.getMapConfByIndex(alliWar.getMapIndex()).getShortestPath(nodeConf.getId());
            extra.setPaths(paths);
        }
        storageManager.create(extra);
        return npcTroop;
    }

    public AlliPveNpcTroopExtra getAlliPveExtra(long troopId) {
        return storageManager.get(AlliPveNpcTroopExtra.class, troopId);
    }

    public AlliPveBattleReport getBattleReport(long id) {
        return storageManager.get(AlliPveBattleReport.class, id);
    }

    public void updateNpcExtra(AlliPveNpcTroopExtra npcExtra) {
        storageManager.update(npcExtra);
    }

    public AlliPveTroopInfo createTroop(UserInfo user, long warId) {
        AlliPveTroopInfo troop = new AlliPveTroopInfo();
        troop.setUserId(user.getId());
        troop.setWarId(warId);
        long userHeadQuarterId = AlliancePveWarService.instance.getHeadQuarterNode(user.getId(), warId);
        Assertion.isTrue(userHeadQuarterId > 0, RPCErrorType.ErrorAllianceBattleServerMaintain, "userId:%s,allianceId:%s,currentWarId:%s headQuarter error", user.getId(), user.getAllianceId());
        troop.setWarId(warId);
        storageManager.create(troop);
        syncUpdateView(troop);
        return troop;
    }

    public void removeNpcTroop(AlliPveTroopInfo troop) {
        LoggerService.debug("allipve lose npc troop id:{},nodeId:{}", troop.getId(), troop.getToNodeId());
        AlliPveTroopService.instance.deleteTroop(troop);
        AlliPveNpcTroopExtra extra = AlliPveTroopService.instance.getAlliPveExtra(troop.getId());
        AlliPveTroopService.instance.deleteNpcExtra(extra);
        ScheduleEventManager.instance.cancelFuture(AlliPveNpcMoveEvent.getEventId(extra.getId()));
    }

    public void invalidNpcTroop(AlliPveTroopInfo troop) {
        LoggerService.debug("invalidNpcTroop lose npc troop id:{},nodeId:{}", troop.getId(), troop.getToNodeId());
        troop.setValid(false);
        AlliPveTroopService.instance.update(troop);
        AlliPveNpcTroopExtra extra = AlliPveTroopService.instance.getAlliPveExtra(troop.getId());
        ScheduleEventManager.instance.cancelFuture(AlliPveNpcMoveEvent.getEventId(extra.getId()));
    }

    public void speedUpTroop(AlliPveTroopInfo troopInfo, long timeLeft, long marchTime) {
        AlliPveBattleLogic.instance.speedUpTroop(troopInfo, timeLeft, marchTime);
    }

    public void createNewTroop(AlliPveTroopInfo newTroop) {
        storageManager.create(newTroop);

    }

    public void checkRelogin(UserInfo user, Object raidId) {
        try {
            if (raidId != null) {
                long rid = MathUtils.parseLong(raidId);
                WorldAllianceRaid worldRaid = WorldAllianceRaidManager.getInstance().getReadRaid(rid);
                if (worldRaid != null) {
                    LoggerService.trace("alliPve troop service check login userId:{}", user.getId());
                    RPCSyncAlliBattle.Response resp = AlliancePveWarService.instance.createSyncAlliBattleResponse(user, worldRaid);
                    resp.sid = 0;
                    resp.success = true;
                    WorldMessageManager.instance.send(user.getId(), resp);
                }
            }
        } catch (Exception e) {
            LoggerService.error("alliance pve check login error", e);
        }
    }
}
