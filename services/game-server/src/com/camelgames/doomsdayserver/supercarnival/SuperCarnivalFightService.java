package com.camelgames.doomsdayserver.supercarnival;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarAllianceScoreLog;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarBattleLog;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarKillLog;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarUserScoreLog;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.KillScoreManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalIndependentActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFightService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

public class SuperCarnivalFightService {

    public static SuperCarnivalFightService instance = new SuperCarnivalFightService();

    public static Set<String> syncSet = Sets.newHashSet();

    public void recordKillScore(UserInfo user, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Set<Long> attackers, Set<Long> defenders, float globalKillRate, boolean isAttackerWin, Map<Long, Map<Integer, Double>> specialArmyDamageMap, boolean isCarnivalCity) {
        if (SpaceWarFightService.instance.isSpaceWarFight(attackers, defenders)) {
            long score = calcScore(user, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, globalKillRate, specialArmyDamageMap);
            recordKill(user.getId(), score, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, isAttackerWin, specialArmyDamageMap, isCarnivalCity);
        }
    }

    private void recordKill(long userId, long score, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackerIds, boolean isAttackerWin, Map<Long, Map<Integer, Double>> specialDamageMap, boolean isCarnivalCity) {
        if (score == 0)
            return;
        SuperCarnivalWar currentWar = SuperCarnivalService.instance.getCurrentWar();
        if (currentWar == null || !currentWar.isFight())
            return;
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser == null) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);

        String userName = "#" + user.getFromServerId() + " " + user.getName();
        String alliName = "";
        if (user.hasAlliance()) {
            AllianceInfo alli = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            if (alli != null) {
                userName = "#" + user.getFromServerId() + " (" + alli.getShortName() + ") " + user.getName();
                alliName = "#" + user.getFromServerId() + " (" + alli.getShortName() + ") " + alli.getName();
            }
        }

        SuperCarnivalWarUserScoreLog userScoreLog = new SuperCarnivalWarUserScoreLog();
        userScoreLog.setWarId(currentWar.getId());
        userScoreLog.setUserId(userId);
        userScoreLog.setAllianceId(worldUser.getAllianceId());
        userScoreLog.setServerId(worldUser.getFromServerId());
        userScoreLog.addScore(score);
        if (user.getLastSyncTime() > 0) {
            userScoreLog.setLastLoginTime(GameUtility.getDateId(user.getLastSyncTime() * Time.Second));
        } else {
            userScoreLog.setLastLoginTime(0);
        }
        userScoreLog.setUserName(userName);
        AccountService.instance.getStorageManager().create(userScoreLog);

        if (worldUser.hasAlliance()) {
            AllianceInfo alli = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            if (alli != null) {
                SuperCarnivalWarAllianceScoreLog alliScoreLog = new SuperCarnivalWarAllianceScoreLog();
                alliScoreLog.setWarId(currentWar.getId());
                alliScoreLog.setAllianceId(worldUser.getAllianceId());
                alliScoreLog.setServerId(worldUser.getFromServerId());
                alliScoreLog.addScore(score);
                alliScoreLog.setAlliName(alliName);
                AccountService.instance.getStorageManager().create(alliScoreLog);
            }
        }
        this.addKillLog(userId, currentWar, killSoliderMap, deathSoliderMap, woundedSoliderMap, specialDamageMap);
        this.addBattleLog(userId, currentWar, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackerIds, isAttackerWin);
    }

    private long calcScore(UserInfo user, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Set<Long> attackers, Set<Long> defenders, float globalKillRate, Map<Long, Map<Integer, Double>> specialArmyDamageMap) {
        long addScore = 0;
        SuperCarnivalWar currentWar = SuperCarnivalService.instance.getCurrentWar();
        if (currentWar == null || !currentWar.isFight()) {
            return addScore;
        }

        SuperCarnivalActivityConf conf = currentWar.isIndependent() ? SuperCarnivalIndependentActivityManager.instance.getCurAct()
                : SuperCarnivalActivityManager.instance.getCurAct();
        if (conf == null) {
            return addScore;
        }
        try {
            Map<Integer, Integer> allDeathSoldiers = new HashMap<Integer, Integer>();
            float rate = KillScoreManager.calcKillSoliderRate(user.getId(), killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, globalKillRate, allDeathSoldiers, false);
            long originalScore = conf.getScore(allDeathSoldiers, attackers.contains(user.getId()));
            addScore = (long) (originalScore * rate);
            long specialScore = conf.getSpecialDamageScore(specialArmyDamageMap.getOrDefault(user.getId(), new HashMap<>()), attackers.contains(user.getId()));
            addScore += (long) (specialScore * rate);
            LoggerService.debug(
                    "SuperCarnivalFightService.calcScore!user={}, killMap={}, deathMap={}, woundedMap={}, allDeathMap={}, specialArmyDamageMap={}, isAttack={}， originalScore={}, specialScore={}, rate={}, addScore={}",
                    user.getId(), JsonUtils.toString(killSoliderMap), JsonUtils.toString(deathSoliderMap), JsonUtils.toString(woundedSoliderMap),
                    JsonUtils.toString(allDeathSoldiers), JsonUtils.toString(specialArmyDamageMap), attackers.contains(user.getId()), originalScore, specialScore, rate, addScore);
        } catch (Exception e) {
            LoggerService.error("SpaceWarFightService.recordKillSolider error.", e);
        }
        return addScore;
    }

    public void addKillLog(long userId, SuperCarnivalWar war, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Double>> specialDamageMap) {
        long killCount = 0;
        long woundCount = 0;
        long deadCount = 0;
        double titanDamage = 0;
        double warplaneDamage = 0;
        if (killSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> t = killSoliderMap.get(userId);
            for (int v : t.values()) {
                killCount += v;
            }
        }
        if (deathSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> t = deathSoliderMap.get(userId);
            for (int v : t.values()) {
                deadCount += v;
            }
        }
        if (woundedSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> t = woundedSoliderMap.get(userId);
            for (int v : t.values()) {
                woundCount += v;
            }
        }
        if (specialDamageMap.containsKey(userId)) {
            Map<Integer, Double> t = specialDamageMap.get(userId);
            for (int g : t.keySet()) {
                if (GlobalType.isTitan(g)) {
                    titanDamage += t.get(g);
                } else if (GlobalType.isFighter(g)) {
                    warplaneDamage += t.get(g);
                }
            }
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        SuperCarnivalWarKillLog flag = new SuperCarnivalWarKillLog();
        flag.setUserId(user.getId());
        flag.setWarId(war.getId());
        flag.setWarTime(war.getStartTime());
        flag.setUserServerId(user.getFromServerId());
        flag.setBattleServerId(ConstantConfig.server_id);
        flag.setKillCount(killCount);
        flag.setWoundCount(woundCount);
        flag.setDeadCount(deadCount);
        flag.setTitanDamage(titanDamage);
        flag.setWarPlaneDamage(warplaneDamage);
        AccountService.instance.getStorageManager().create(flag);
    }

    public void addBattleLog(long userId, SuperCarnivalWar war, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackerIds, boolean isAttackerWin) {
        long killCount = 0;
        long deadCount = 0;
        if (killSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> t = killSoliderMap.get(userId);
            for (int v : t.values()) {
                killCount += v;
            }
        }
        if (deathSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> t = deathSoliderMap.get(userId);
            for (int v : t.values()) {
                deadCount += v;
            }
        }
        if (woundedSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> t = woundedSoliderMap.get(userId);
            for (int v : t.values()) {
                deadCount += v;
            }
        }
        long atkWinCnt = 0;
        long defWinCnt = 0;
        if (attackerIds.contains(userId)) {
            if (isAttackerWin) {
                atkWinCnt = 1;
            }
        } else {
            if (!isAttackerWin) {
                defWinCnt = 1;
            }
        }

        SuperCarnivalWarBattleLog log = this.findBattleLog(userId, war.getId());
        if (log == null) {
            log = new SuperCarnivalWarBattleLog();
            log.setUserId(userId);
            log.setWarId(war.getId());
            log.addKillCount(killCount);
            log.addDeadCount(deadCount);
            log.addAtkWin(atkWinCnt);
            log.addDefWin(defWinCnt);
            AccountService.instance.getStorageManager().create(log);
        } else {
            log.addKillCount(killCount);
            log.addDeadCount(deadCount);
            log.addAtkWin(atkWinCnt);
            log.addDefWin(defWinCnt);
            AccountService.instance.getStorageManager().update(log);
        }
    }

    public SuperCarnivalWarBattleLog findBattleLog(long userId, long warId) {
        List<SuperCarnivalWarBattleLog> logs = AccountService.instance.getStorageManager().query(SuperCarnivalWarBattleLog.class, userId);
        for (SuperCarnivalWarBattleLog log : logs) {
            if (log.getWarId() == warId) {
                return log;
            }
        }
        return null;
    }

}
