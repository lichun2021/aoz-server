package com.camelgames.doomsdayserver.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmer;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerAlli;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerCollect;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerLocate;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerMarch;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerName;
import com.camelgames.doomsdayserver.bean.goldfarmer.GoldFarmerRob;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 记录统计1v1单人进攻胜利的情况,用来查找玩家的资源流向,只要资源商出了一次货,就可以查到
 */
public class GoldFarmerService {

    public static GoldFarmerService instance = new GoldFarmerService();

    public void createLog(GoldFarmer log) {
        AccountService.instance.getStorageManager().create(log);
    }

    public void createLog(GoldFarmerRob log) {
        AccountService.instance.getStorageManager().create(log);
    }

    private int getNowDateId() {
        return Integer.parseInt(new SimpleDateFormat("yyyyMMdd").format(new Date(Time.nowLong())).replace("-", ""));
    }

    private void fillBasicLog(GoldFarmer log, long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        log.setUserId(user.getId());
        log.setDateId(getNowDateId());
        log.setName(user.getName());
        log.setAllianceId(user.getAllianceId());
        if (user.hasAlliance()) {
            AllianceInfo alli = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            if (alli != null) {
                log.setAlliFull(alli.getName());
                log.setAlliShort(alli.getShortName());
            }
        }
        log.setDeviceId(getDeviceId(userId));
        log.setIp(getIp(userId));
        log.setUserLvl(user.getLevel());
        log.setCityLvl(CityService.instance.getCityLevel(userId));
        log.setServerId(user.getFromServerId());
    }

    public void logMoveCity(UserInfo user, CityMoveType moveType, long fromNode, long toNode) {
        GoldFarmerLocate log = new GoldFarmerLocate();
        fillBasicLog(log, user.getId());
        log.setMoveType(moveType.id());
        log.setFromNode(fromNode);
        log.setToNode(toNode);
        this.createLog(log);
    }

    public void logChangeName(UserInfo user, String oldName) {
        GoldFarmerName log = new GoldFarmerName();
        fillBasicLog(log, user.getId());
        log.setOldName(oldName);
        this.createLog(log);
    }

    public void logAlli(UserInfo user, AllianceInfo alli, boolean joinAlli) {
        GoldFarmerAlli log = new GoldFarmerAlli();
        fillBasicLog(log, user.getId());
        log.setAllianceId(alli.getId());
        log.setAlliFull(alli.getName());
        log.setAlliShort(alli.getShortName());
        log.setJoinAlli(joinAlli ? 1 : 0);
        this.createLog(log);
    }

    public void logFarm(UserInfo user, long farmNode, int gid, int count) {
        if (count == 0) {
            return;
        }
        GoldFarmerCollect log = new GoldFarmerCollect();
        fillBasicLog(log, user.getId());
        log.setCityNode(user.getCityNodeId());
        log.setFarmNode(farmNode);
        log.addResource(gid, count);
        this.createLog(log);
    }

    private String getIp(long userId) {
        String ip = AccountExtService.instance.getUserIp(userId);
        return Strings.isNullOrEmpty(ip) ? "" : ip;
    }

    private String getDeviceId(long userId) {
        String deviceId = AccountExtService.instance.getCurrentDeviceId(userId);
        return Strings.isNullOrEmpty(deviceId) ? "" : deviceId;
    }

    private int getUserOnline(long userId) {
        WorldUser atkw = WorldUserManager.getInstance().getUserRead(userId);
        return atkw != null && atkw.isOnline() ? 1 : 0;
    }

    private long getTotal(long userId, Map<Long, Map<Integer, Integer>> userSoliderMap) {
        long total = 0;
        Map<Integer, Integer> map = userSoliderMap.get(userId);
        if (map != null) {
            for (int v : map.values()) {
                total += v;
            }
        }
        return total;
    }

    public void logBattle(MapNode battleNode, List<Long> userIds, Set<Long> attackerIds, Set<Long> defenderIds, boolean isAttackerWin, boolean quickFight, Map<Long, Integer> powerLoseMap,
            Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, List<Integer>> robMap) {
        if (!battleNode.isCity() || attackerIds.size() != 1 || defenderIds.size() != 1 || !isAttackerWin) {
            return;
        }
        long attackerId = Lists.newArrayList(attackerIds).get(0);
        UserInfo atkUser = AccountService.instance.getUserInfo(attackerId);

        long defenderId = Lists.newArrayList(defenderIds).get(0);
        UserInfo defUser = AccountService.instance.getUserInfo(defenderId);

        for (long userId : userIds) {
            GoldFarmerRob log = new GoldFarmerRob();
            log.setUserId(userId);
            log.setDateId(this.getNowDateId());
            log.setAtkId(atkUser.getId());
            log.setAtkIp(getIp(attackerId));
            log.setAtkName(atkUser.getName());
            log.setAtkDeviceId(getDeviceId(attackerId));
            log.setAtkOnline(getUserOnline(attackerId));
            log.setAtkUserLvl(atkUser.getLevel());
            log.setAtkCityLvl(CityService.instance.getCityLevel(attackerId));
            log.setAtkAlliId(atkUser.getAllianceId());
            if (atkUser.hasAlliance()) {
                WorldAlliance alli = WorldAllianceManager.getInstance().getAllianceRead(atkUser.getAllianceId());
                if (alli != null) {
                    log.setAtkAlliFull(alli.getName());
                    log.setAtkAlliShort(alli.getShortName());
                }
            }
            log.setAtkServer(atkUser.getFromServerId());
            log.setAtkNode(atkUser.getCityNodeId());
            log.setAtkSurvive(getTotal(atkUser.getId(), survivedSoldierMap));
            log.setAtkDeath(getTotal(atkUser.getId(), deathSoliderMap));
            log.setAtkWound(getTotal(atkUser.getId(), woundedSoliderMap));
            log.setAtkKill(getTotal(atkUser.getId(), killSoliderMap));
            log.setAtkPower(powerLoseMap.containsKey(atkUser.getId()) ? powerLoseMap.get(atkUser.getId()) : 0);
            log.setDefId(defUser.getId());
            log.setDefIp(getIp(defenderId));
            log.setDefName(defUser.getName());
            log.setDefDeviceId(getDeviceId(defenderId));
            log.setDefOnline(getUserOnline(defenderId));
            log.setDefUserLvl(defUser.getLevel());
            log.setDefCityLvl(CityService.instance.getCityLevel(defenderId));
            log.setDefAlliId(defUser.getAllianceId());
            if (defUser.hasAlliance()) {
                WorldAlliance alli = WorldAllianceManager.getInstance().getAllianceRead(defUser.getAllianceId());
                if (alli != null) {
                    log.setDefAlliFull(alli.getName());
                    log.setDefAlliShort(alli.getShortName());
                }
            }
            log.setDefServer(defUser.getFromServerId());
            log.setDefNode(defUser.getCityNodeId());
            log.setDefSurvive(getTotal(defUser.getId(), survivedSoldierMap));
            log.setDefDeath(getTotal(defUser.getId(), deathSoliderMap));
            log.setDefWound(getTotal(defUser.getId(), woundedSoliderMap));
            log.setDefKill(getTotal(defUser.getId(), killSoliderMap));
            log.setDefPower(powerLoseMap.containsKey(defUser.getId()) ? powerLoseMap.get(defUser.getId()) : 0);
            log.setQuickFight(quickFight ? 1 : 0);
            log.addRobMap(robMap.get(atkUser.getId()));
            log.setWin(userId == attackerId ? 1 : 0);
            this.createLog(log);
        }
    }

    public void logMarch(TroopInfo troop, boolean createTroop) {
        if (troop.getUserId() == UserInfo.ADMIN_USER || troop.getUserId() == UserInfo.NO_USER || troop.getUserId() == UserInfo.NPC_USER) {
            return;
        }
        Map<Integer, Integer> map = Maps.newHashMap(troop.getSoldiers());
        if (map.isEmpty()) {
            return;
        }
        GoldFarmerMarch log = new GoldFarmerMarch();
        fillBasicLog(log, troop.getUserId());
        log.setFromNode(troop.getFromNodeId());
        log.setToNode(troop.getToNodeId());
        log.setDestNode(troop.getRallyNodeId());
        log.setMarchType(troop.getMarchType().id());
        log.setMarchTime(troop.getMarchTime());
        log.setTroopId(troop.getId());
        log.setSoldiers(map);
        log.setSoldierCount(troop.getSoliderCount());
        log.setCreateTroop(createTroop);
        this.createLog(log);
    }

}
