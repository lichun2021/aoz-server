package com.camelgames.doomsdayserver.supercycle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.KillScoreManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.SuperCycleActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFightService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalDbToolManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalUserScoreInCCLog;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRobScoreLog;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleGroup;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarRealm;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleKillRecord;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class SuperCycleManager {

    public static SuperCycleManager instance = new SuperCycleManager();

    /**
     * 加载最近一段时间内所有服务器的所有SuperCycleWar
     */
    private ConcurrentMap<Long, SuperCycleWar> allServerWarMap = Maps.newConcurrentMap();

    public void loadInitData() {
        Set<Long> weekStartTimes = Sets.newHashSet();
        long weekStartTime = Time.mondayOfCurrentWeek(Time.nowLong());
        for (int i = 0; i < 10; i++) {
            weekStartTimes.add(weekStartTime + Time.Week * i);
            weekStartTimes.add(weekStartTime - Time.Week * i);
        }
        List<Long> warIds = SuperCycleDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList("select id from " + SuperCycleWar.EntryTableName + " where week_start_time in ("
                + GameUtility.convertListToString(weekStartTimes) + ")", Long.class);
        this.allServerWarMap = SuperCycleDbToolManager.instance.loadSpecifyWars(warIds);
    }

    /**
     * getCurrentWar 这个类中最关键的方法,根据user的serverId取指定server的SuperCycleWar
     * 
     * 时空,大循环分成三种情况,以1,2服为例
     * 
     * 情况一:1服普通大循环SuperCycleWar=10000,2服普通大循环SuperCycleWar=20000,不开时空,两个互不影响
     *
     * 情况二:1服普通大循环SuperCycleWar=10000,2服普通大循环SuperCycleWar=20000,同时1,2服打同一场时空SpaceWar=30000
     * ******1服玩家在2服杀敌记录积分的时候必须根据user的serverId取指定server的SuperCycleWar,不然记录到SuperCycleBatchOperation中war_id=20000会出错
     * 
     * 情况三:1服跨服大循环SuperCycleWar=10000,2服跨服大循环SuperCycleWar=10000,同时1,2服打同一场时空SpaceWar=30000
     * 
     */
    public SuperCycleWar getCurrentWar(int serverId) {
        long weekStartTime = Time.mondayOfCurrentWeek(Time.nowLong());
        SuperCycleWar resultWar = null;
        for (SuperCycleWar war : this.allServerWarMap.values()) {
            if (war.getWeekStartTime() == weekStartTime && war.getRealmMap().containsKey(serverId)) {
                for (SuperCycleWarRealm realm : war.getRealmMap().values()) {
                    if (realm.getServerId() == serverId) {
                        if (resultWar == null || war.getId() > resultWar.getId()) {
                            resultWar = war;
                            break;
                        }
                    }
                }
            }
        }
        return resultWar;
    }

    public void recordPower(UserInfo user, int power) {
        Map<Integer, Long> ext = Maps.newHashMap();
        ext.put(1, (long) power);
        recordScore(user, SuperCycleType.power_score, ext, 1.0f, false, null);
    }

    public void recordRecruit(UserInfo user, Map<Integer, Integer> soliders) {
        Map<Integer, Long> ext = Maps.newHashMap();
        for (Entry<Integer, Integer> ent : soliders.entrySet()) {
            long newCount = ent.getValue();
            ext.put(ent.getKey(), newCount);
        }
        recordScore(user, SuperCycleType.recruit_score, ext, 1.0f, false, null);
    }

    public void recordFarm(UserInfo user, int gid, int num) {
        Map<Integer, Long> ext = Maps.newHashMap();
        ext.put(gid, (long) num);
        recordScore(user, SuperCycleType.farm_score, ext, 1.0f, false, null);
    }

    public void recordNpc(UserInfo user, int level) {
        Map<Integer, Long> ext = Maps.newHashMap();
        ext.put(level, 1l);
        recordScore(user, SuperCycleType.npc_score, ext, 1.0f, false, null);
    }

    public void recordKill(UserInfo user, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Set<Long> attackers, Set<Long> defenders, float globalKillRate, boolean isUserRateLimit, Map<Long, Map<Integer, Double>> specialDamageMap) {
        SuperCycleWar war = this.getCurrentWar(user.getFromServerId());
        if (war == null || !war.isKillEvent()) {
            return;
        }
        boolean fightSpaceWar = SpaceWarFightService.instance.isSpaceWarFight(attackers, defenders);
        //        if (fightSpaceWar) {
        //            globalKillRate = 1.0f;
        //        }
        SuperCycleGroup groupType = SuperCycleGroup.getGroup(war);
        if (!fightSpaceWar && groupType == SuperCycleGroup.SpaceWar) {
            return;
        }
        try {
            boolean reduction = fightSpaceWar ? false : true;
            Map<Long, Float> cycleActivityKillRates = new HashMap<Long, Float>();
            Map<String, Float> cycleActivityIpRates = Maps.newHashMap();
            Map<String, Float> cycleActivityDeviceIdRates = Maps.newHashMap();
            if (reduction) {
                if (isUserRateLimit && attackers.contains(user.getId())) {
                    cycleActivityKillRates.putAll(this.getKillPointRatio(user));
                    cycleActivityIpRates.putAll(this.getKillPointIpRatio(user));
                    cycleActivityDeviceIdRates.putAll(this.getKillPointDeviceIdRatio(user));
                }
            }

            Map<Integer, Integer> allDeathSoldiers = new HashMap<Integer, Integer>();
            float rate = 1.0f;
            rate = KillScoreManager.calcKillSoliderRate(user.getId(), killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, globalKillRate,
                    allDeathSoldiers, isUserRateLimit, cycleActivityKillRates, cycleActivityIpRates, cycleActivityDeviceIdRates);

            Map<Integer, Long> ext = Maps.newHashMap();
            for (Entry<Integer, Integer> ent : allDeathSoldiers.entrySet()) {
                ext.put(ent.getKey(), (long) ent.getValue());
            }
            recordScore(user, SuperCycleType.kill_score, ext, rate, false, specialDamageMap);
        } catch (Exception e) {
            LoggerService.error("CycleGroupRankActManager.recordKillSolider error.", e);
        }
    }

    public void recordCarnivalKill(UserInfo user, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Set<Long> attackers, Set<Long> defenders, float globalKillRate, Map<Long, Map<Integer, Double>> specialDamageMap, boolean isSuperCarnivalCity) {
        SuperCycleWar war = this.getCurrentWar(user.getFromServerId());
        if (war == null) {
            return;
        }
        SuperCycleType warType = null;
        if (war.isCarnival1Event()) {
            warType = SuperCycleType.carnival1_score;
        }
        if (warType == null) {
            return;
        }
        boolean fightSpaceWar = SpaceWarFightService.instance.isSpaceWarFight(attackers, defenders);
        if (!fightSpaceWar) {
            return;
        }
        try {
            Map<Integer, Integer> allDeathSoldiers = new HashMap<Integer, Integer>();
            float rate = KillScoreManager.calcKillSoliderRate(user.getId(), killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, globalKillRate, allDeathSoldiers, false);

            Map<Integer, Long> ext = Maps.newHashMap();
            for (Entry<Integer, Integer> ent : allDeathSoldiers.entrySet()) {
                ext.put(ent.getKey(), (long) ent.getValue());
            }
            boolean carnivalDef = defenders.contains(user.getId()) && !isSuperCarnivalCity;
            recordCarnivalKillScore(user, warType, ext, rate, carnivalDef, specialDamageMap,isSuperCarnivalCity);
        } catch (Exception e) {
            LoggerService.error("CycleGroupRankActManager.recordKillSolider error.", e);
        }
    }
    
    private void recordCarnivalKillScore(UserInfo user, SuperCycleType cycleType, Map<Integer, Long> superCycleExtMap, float rate, boolean carnivalDef, Map<Long, Map<Integer, Double>> specialDamageMap, boolean isSuperCarnivalCity) {
        SuperCycleActivityConf conf = SuperCycleActivityManager.instance.getCurAct();
        if (conf == null) {
            return;
        }
        SuperCycleWar war = this.getCurrentWar(user.getFromServerId());
        if (war == null || (cycleType == SuperCycleType.power_score && !war.isPowerEvent()) || (cycleType == SuperCycleType.recruit_score && !war.isRecruitEvent())
                || (cycleType == SuperCycleType.farm_score && !war.isFarmEvent()) || (cycleType == SuperCycleType.npc_score && !war.isNpcEvent()) || (cycleType == SuperCycleType.kill_score && !war
                        .isKillEvent())
                || (cycleType == SuperCycleType.carnival1_score && !war.isCarnival1Event())) {
            return;
        }
        long score = conf.getScore(war, cycleType, superCycleExtMap, carnivalDef);
        score = (int) (score * rate);
        if (specialDamageMap != null) {
            long specialScore = conf.getSpecialDamageScore(war, cycleType, specialDamageMap.getOrDefault(user.getId(), new HashMap<>()), carnivalDef);
            score += (int) (specialScore * rate);
        }
        if (score == 0) {
            return;
        }
        
        if(isSuperCarnivalCity) {
        	score = (long)(score * GlobalConf.instance.getKeDayPointReduction());
        }

        String userName = "#" + user.getFromServerId() + " " + user.getName();
        String alliName = "";
        if (user.hasAlliance()) {
            AllianceInfo alli = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            if (alli != null) {
                userName = "#" + user.getFromServerId() + " (" + alli.getShortName() + ") " + user.getName();
                alliName = "#" + user.getFromServerId() + " (" + alli.getShortName() + ") " + alli.getName();
            }
        }
        SuperCycleBatchOperation o = new SuperCycleBatchOperation();
        o.setUserId(user.getId());
        o.setAllianceId(user.getAllianceId());
        o.setServerId(user.getFromServerId());
        o.setWarId(war.getId());
        o.setCityLvl(CityService.instance.getCityLevel(user.getId()));
        o.addScore(cycleType, score, userName, alliName);
        AccountService.instance.getStorageManager().create(o);
        
        SuperCarnivalWar currentWar = SuperCarnivalService.instance.getCurrentWar();
        if(currentWar!= null && isSuperCarnivalCity) {
        	SuperCarnivalWarRobScoreLog robScoreLog = SuperCarnivalDbToolManager.instance.findWarRobScoreLog(currentWar.getId(), user.getAllianceId());
            if(robScoreLog != null) {
            	robScoreLog.setBattleScore(robScoreLog.getBattleScore() + score);
            	SuperCarnivalDbToolManager.instance.updateWarRobScoreLog(robScoreLog);
            }
            
            SuperCarnivalUserScoreInCCLog userScoreInCCLog = SuperCarnivalDbToolManager.instance.findUserScoreInCCLog(currentWar.getId(), user.getId());
            if(userScoreInCCLog == null) {
            	userScoreInCCLog = new SuperCarnivalUserScoreInCCLog();
            	userScoreInCCLog.setWarId(currentWar.getId());
            	userScoreInCCLog.setUserId(user.getId());
            	userScoreInCCLog.setServerId(user.getFromServerId());
            	userScoreInCCLog.setScore(score);
            	SuperCarnivalDbToolManager.instance.createUserScoreInCCLog(userScoreInCCLog);
            	LoggerService.debug("recordCarnivalKillScore create user:{},score:{},id:{}",userScoreInCCLog.getUserId(),score,userScoreInCCLog.getId());
            }else {
            	userScoreInCCLog.setScore(userScoreInCCLog.getScore() + score);
                LoggerService.debug("recordCarnivalKillScore update user:{},score:{},id:{}",userScoreInCCLog.getUserId(),score,userScoreInCCLog.getId());
                SuperCarnivalDbToolManager.instance.updateUserScoreInCCLog(userScoreInCCLog);
			}
            
        }

        addSuperCycleScoreLog(user.getId(), war.getId(), cycleType, score);

        updateKillRecord(user.getId(), war.getId(), null, null, null, cycleType, superCycleExtMap);
    }
    

    private void recordScore(UserInfo user, SuperCycleType cycleType, Map<Integer, Long> superCycleExtMap, float rate, boolean carnivalDef, Map<Long, Map<Integer, Double>> specialDamageMap) {
        SuperCycleActivityConf conf = SuperCycleActivityManager.instance.getCurAct();
        if (conf == null) {
            return;
        }
        SuperCycleWar war = this.getCurrentWar(user.getFromServerId());
        if (war == null || (cycleType == SuperCycleType.power_score && !war.isPowerEvent()) || (cycleType == SuperCycleType.recruit_score && !war.isRecruitEvent())
                || (cycleType == SuperCycleType.farm_score && !war.isFarmEvent()) || (cycleType == SuperCycleType.npc_score && !war.isNpcEvent()) || (cycleType == SuperCycleType.kill_score && !war
                        .isKillEvent())
                || (cycleType == SuperCycleType.carnival1_score && !war.isCarnival1Event())) {
            return;
        }
        long score = conf.getScore(war, cycleType, superCycleExtMap, carnivalDef);
        score = (int) (score * rate);
        if (specialDamageMap != null) {
            long specialScore = conf.getSpecialDamageScore(war, cycleType, specialDamageMap.getOrDefault(user.getId(), new HashMap<>()), carnivalDef);
            score += (int) (specialScore * rate);
        }
        if (score == 0) {
            return;
        }

        String userName = "#" + user.getFromServerId() + " " + user.getName();
        String alliName = "";
        if (user.hasAlliance()) {
            AllianceInfo alli = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            if (alli != null) {
                userName = "#" + user.getFromServerId() + " (" + alli.getShortName() + ") " + user.getName();
                alliName = "#" + user.getFromServerId() + " (" + alli.getShortName() + ") " + alli.getName();
            }
        }
        SuperCycleBatchOperation o = new SuperCycleBatchOperation();
        o.setUserId(user.getId());
        o.setAllianceId(user.getAllianceId());
        o.setServerId(user.getFromServerId());
        o.setWarId(war.getId());
        o.setCityLvl(CityService.instance.getCityLevel(user.getId()));
        o.addScore(cycleType, score, userName, alliName);
        AccountService.instance.getStorageManager().create(o);

        addSuperCycleScoreLog(user.getId(), war.getId(), cycleType, score);

        updateKillRecord(user.getId(), war.getId(), null, null, null, cycleType, superCycleExtMap);
    }

    public SuperCycleKillRecord getKillRecord(long userId, long warId) {
        List<SuperCycleKillRecord> list = AccountService.instance.getStorageManager().query(SuperCycleKillRecord.class, userId);
        for (SuperCycleKillRecord l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        SuperCycleKillRecord record = new SuperCycleKillRecord();
        record.setUserId(userId);
        record.setWarId(warId);
        AccountService.instance.getStorageManager().create(record);
        return record;
    }

    public void updateKillRecord(long userId, long warId, Long defUser, String defIp, String defDev, SuperCycleType superCycleType, Map<Integer, Long> superCycleExtMap) {
        SuperCycleKillRecord record = getKillRecord(userId, warId);
        record.setData(defUser, defIp, defDev, superCycleType, superCycleExtMap);
        AccountService.instance.getStorageManager().update(record);
    }

    public void setSkillSoldierLimit(Set<Long> attackers, Set<Long> defenders, long mainSefUserId, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        boolean fightSpaceWar = SpaceWarFightService.instance.isSpaceWarFight(attackers, defenders);
        if (fightSpaceWar) {
            return;
        }
        try {
            for (Long attackerUserId : attackers) {
                if (attackerUserId == UserInfo.NO_USER) {
                    continue;
                }
                UserInfo user = AccountService.instance.getUserInfo(attackerUserId);
                SuperCycleWar war = this.getCurrentWar(user.getFromServerId());
                if (war == null || !war.isKillEvent()) {
                    continue;
                }
                for (Long defanceUserId : defenders) {
                    if (defanceUserId == UserInfo.NO_USER) {
                        continue;
                    }
                    if (defanceUserId == mainSefUserId || CycleGroupRankActManager.getDefenceSolderPopCount(defanceUserId, woundedSoliderMap,
                            deathSoliderMap) >= GlobalConf.instance.getAssistDefenseMinTroops()) {
                        updateKillRecord(attackerUserId, war.getId(), defanceUserId, AccountExtService.instance.getUserIp(defanceUserId), AccountExtService.instance.getCurrentDeviceId(defanceUserId),
                                null, null);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("CycleGroupRankActManager.recordKillSolider error.", e);
        }
    }

    private Map<Long, Float> getKillPointRatio(UserInfo user) {
        Map<Long, Float> map = new HashMap<Long, Float>();
        SuperCycleWar war = this.getCurrentWar(user.getFromServerId());
        if (war == null || !war.isKillEvent()) {
            return map;
        }
        SuperCycleKillRecord record = this.getKillRecord(user.getId(), war.getId());
        if (record == null || GlobalConf.instance.getKillPointRatio() == null || GlobalConf.instance.getKillPointRatio().size() == 0) {
            return map;
        }

        for (Entry<Long, Integer> entry : record.getDefUserMap().entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getKillPointRatio().size()) {
                limit = GlobalConf.instance.getKillPointRatio().get(value);
            } else {
                limit = GlobalConf.instance.getKillPointRatio().get(GlobalConf.instance.getKillPointRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;

    }

    private Map<String, Float> getKillPointIpRatio(UserInfo user) {
        Map<String, Float> map = new HashMap<String, Float>();
        SuperCycleWar war = this.getCurrentWar(user.getFromServerId());
        if (war == null || !war.isKillEvent()) {
            return map;
        }
        SuperCycleKillRecord record = this.getKillRecord(user.getId(), war.getId());
        if (record == null || GlobalConf.instance.getKillPointIpRatio() == null || GlobalConf.instance.getKillPointIpRatio().size() == 0) {
            return map;
        }
        for (Entry<String, Integer> entry : record.getDefIpMap().entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getKillPointIpRatio().size()) {
                limit = GlobalConf.instance.getKillPointIpRatio().get(value);
            } else {
                limit = GlobalConf.instance.getKillPointIpRatio().get(GlobalConf.instance.getKillPointIpRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;
    }

    private Map<String, Float> getKillPointDeviceIdRatio(UserInfo user) {
        Map<String, Float> map = new HashMap<String, Float>();
        SuperCycleWar war = this.getCurrentWar(user.getFromServerId());
        if (war == null || !war.isKillEvent()) {
            return map;
        }
        SuperCycleKillRecord record = this.getKillRecord(user.getId(), war.getId());
        if (record == null || GlobalConf.instance.getKillPointDeviceIdRatio() == null || GlobalConf.instance.getKillPointDeviceIdRatio().size() == 0) {
            return map;
        }
        for (Entry<String, Integer> entry : record.getDefDevMap().entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getKillPointDeviceIdRatio().size()) {
                limit = GlobalConf.instance.getKillPointDeviceIdRatio().get(value);
            } else {
                limit = GlobalConf.instance.getKillPointDeviceIdRatio().get(GlobalConf.instance.getKillPointDeviceIdRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;
    }

    public void addSuperCycleScoreLog(long userId, long warId, SuperCycleType scoreType, long score) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(warId), scoreType.name(), String.valueOf(score));
            log.setLogName("super_cycle_score");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add building timeleft log error");
        }
    }

}
