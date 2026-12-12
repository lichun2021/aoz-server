package com.camelgames.doomsdayserver.spacewar;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.SpaceWarBattleLog;
import com.camelgames.doomsdayserver.bean.SpaceWarKillFlag;
import com.camelgames.doomsdayserver.bean.SpaceWarRewardFlag;
import com.camelgames.doomsdayserver.bean.SpaceWarUserFlag;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class SpaceWarFlagService {

    public static SpaceWarFlagService instance;

    protected GameStorageManager storageManager;

    public SpaceWarFlagService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createRewardFlag(SpaceWarRewardFlag flag) {
        this.storageManager.create(flag);
    }

    public void updateRewardFlag(SpaceWarRewardFlag flag) {
        this.storageManager.update(flag);
    }

    public List<SpaceWarRewardFlag> findRewardFlags(long warId) {
        return this.storageManager.query(SpaceWarRewardFlag.class, warId);
    }

    public void createUserFlag(SpaceWarUserFlag flag) {
        this.storageManager.create(flag);
    }

    public void updateUserFlag(SpaceWarUserFlag flag) {
        this.storageManager.update(flag);
    }

    public SpaceWarUserFlag findUserFlag(long warId, long userId) {
        List<SpaceWarUserFlag> flags = this.storageManager.query(SpaceWarUserFlag.class, userId);
        for (SpaceWarUserFlag flag : flags) {
            if (flag.getWarId() == warId)
                return flag;
        }
        return null;
    }

    public void moveInOtherSvr(long warId, long userId, long allianceId, long nodeId) {
        SpaceWarUserFlag flag = this.findUserFlag(warId, userId);
        if (flag == null) {
            flag = new SpaceWarUserFlag();
            flag.setWarId(warId);
            flag.setUserId(userId);
            flag.setAllianceId(allianceId);
            flag.setNodeId(nodeId);
            createUserFlag(flag);
        }
    }

    public void moveInOtherSvr(UserInfo user, long nodeId) {
        if (user.isLocalUser()) {
            return;
        }
        SpaceWar currentWar = SpaceWarService.instance.getCurrentWar();
        if (currentWar == null) {
            return;
        }
        SpaceWarUserFlag flag = this.findUserFlag(currentWar.getId(), user.getId());
        if (flag == null) {
            return;
        }
        flag.setNodeId(nodeId);
        this.updateUserFlag(flag);
    }

    public List<SpaceWarRewardFlag> findUnsendReward() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + SpaceWarRewardFlag.EntryTableName + " where send=0", SpaceWarRewardFlag.class, new Object[] {});
    }

    public void addKillLog(long userId, SpaceWar war, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Double>> specialDamageMap) {
        long killCount = 0;
        long woundCount = 0;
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
                woundCount += v;
            }
        }
        double titanDamage = 0;
        double warplaneDamage = 0;
        if (specialDamageMap.containsKey(userId)) {
            Map<Integer, Double> t = specialDamageMap.get(userId);
            for (int gid : t.keySet()) {
                if (GlobalType.isTitan(gid)) {
                    titanDamage += t.get(gid);
                } else if (GlobalType.isFighter(gid)) {
                    warplaneDamage += t.get(gid);
                }
            }
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        SpaceWarKillFlag flag = new SpaceWarKillFlag();
        flag.setUserId(user.getId());
        flag.setWarId(war.getId());
        flag.setWarTime(war.getStartTime());
        flag.setUserServerId(user.getFromServerId());
        flag.setBattleServerId(ConstantConfig.server_id);
        flag.setKillCount(killCount);
        flag.setWoundCount(woundCount);
        flag.setDeadCount(deadCount);
        flag.setTitanDamage(titanDamage);
        flag.setWarplaneDamage(warplaneDamage);
        this.storageManager.create(flag);
    }

    public void createBattleLog(SpaceWarBattleLog log) {
        this.storageManager.create(log);
    }

    public void updateBattleLog(SpaceWarBattleLog log) {
        this.storageManager.update(log);
    }

    public SpaceWarBattleLog findBattleLog(long userId, long warId) {
        List<SpaceWarBattleLog> logs = this.storageManager.query(SpaceWarBattleLog.class, userId);
        for (SpaceWarBattleLog log : logs) {
            if (log.getWarId() == warId) {
                return log;
            }
        }
        return null;
    }

    public void addBattleLog(long userId, SpaceWar war, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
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

        SpaceWarBattleLog log = this.findBattleLog(userId, war.getId());
        if (log == null) {
            log = new SpaceWarBattleLog();
            log.setUserId(userId);
            log.setWarId(war.getId());
            log.addKillCount(killCount);
            log.addDeadCount(deadCount);
            log.addAtkWin(atkWinCnt);
            log.addDefWin(defWinCnt);
            this.createBattleLog(log);
        } else {
            log.addKillCount(killCount);
            log.addDeadCount(deadCount);
            log.addAtkWin(atkWinCnt);
            log.addDefWin(defWinCnt);
            this.updateBattleLog(log);
        }
    }

}
