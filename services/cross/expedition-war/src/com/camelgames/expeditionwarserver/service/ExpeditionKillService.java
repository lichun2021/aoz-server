package com.camelgames.expeditionwarserver.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarKillRecord;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWar;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWarManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;

public class ExpeditionKillService {

    public static ExpeditionKillService instance = new ExpeditionKillService();

    public void setSkillSoldierLimit(Set<Long> attackers, Set<Long> defenders, ExpeditionMapNode mapNode, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        if (!mapNode.isCity()) {
            return;
        }
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(mapNode.getWarId());
        if (war == null || !war.inFight()) {
            return;
        }

        long defUserId = mapNode.getUserId();
        {
            ExpeditionWarKillRecord def = this.findKillRecord(defUserId, war.getId(), war.getWarStatus());
            if (def == null) {
                def = new ExpeditionWarKillRecord();
                def.setUserId(defUserId);
                def.setWarId(war.getId());
                def.setWarStatus(war.getWarStatus());
                this.createKillRecord(def);
            }
            for (long uid : attackers) {
                def.addDefendUserId(uid);
            }
            this.updateKillRecord(def);
        }
        {
            for (long atkUserId : attackers) {
                ExpeditionWarKillRecord atk = this.findKillRecord(atkUserId, war.getId(), war.getWarStatus());
                if (atk == null) {
                    atk = new ExpeditionWarKillRecord();
                    atk.setUserId(atkUserId);
                    atk.setWarId(war.getId());
                    atk.setWarStatus(war.getWarStatus());
                    this.createKillRecord(atk);
                }
                atk.addAttackUserId(defUserId);
                this.updateKillRecord(atk);
            }
        }
    }

    public ExpeditionWarKillRecord findKillRecord(long userId, long warId, ExpeditionWarStatus warStatus) {
        List<ExpeditionWarKillRecord> list = ExpeditionWarFlagService.instance.getStorageManager().query(ExpeditionWarKillRecord.class, userId);
        for (ExpeditionWarKillRecord l : list) {
            if (l.getWarId() == warId && l.getWarStatus() == warStatus) {
                return l;
            }
        }
        return null;
    }

    public void createKillRecord(ExpeditionWarKillRecord rec) {
        ExpeditionWarFlagService.instance.getStorageManager().create(rec);
    }

    public void updateKillRecord(ExpeditionWarKillRecord rec) {
        ExpeditionWarFlagService.instance.getStorageManager().update(rec);
    }

    public Map<Long, Float> getKillPointAtkRatio(long userId) {
        Map<Long, Float> map = new HashMap<Long, Float>();
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (user == null || user.getJoinWarId() == 0) {
            return map;
        }
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(user.getJoinWarId());
        if (war == null || !war.inFight()) {
            return map;
        }
        ExpeditionWarKillRecord record = findKillRecord(userId, war.getId(), war.getWarStatus());
        if (record == null || GlobalConf.instance.getExpeditionKillPointAtkRatio() == null || GlobalConf.instance.getExpeditionKillPointAtkRatio().size() == 0) {
            return map;
        }
        for (Entry<Long, Integer> entry : record.getAtkMap().entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getExpeditionKillPointAtkRatio().size()) {
                limit = GlobalConf.instance.getExpeditionKillPointAtkRatio().get(value);
            } else {
                limit = GlobalConf.instance.getExpeditionKillPointAtkRatio().get(GlobalConf.instance.getExpeditionKillPointAtkRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;
    }

    public Map<Long, Float> getKillPointDefRatio(long userId) {
        Map<Long, Float> map = new HashMap<Long, Float>();
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (user == null || user.getJoinWarId() == 0) {
            return map;
        }
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(user.getJoinWarId());
        if (war == null || !war.inFight()) {
            return map;
        }
        ExpeditionWarKillRecord record = findKillRecord(userId, war.getId(), war.getWarStatus());
        if (record == null || GlobalConf.instance.getExpeditionKillPointDefRatio() == null || GlobalConf.instance.getExpeditionKillPointDefRatio().size() == 0) {
            return map;
        }
        for (Entry<Long, Integer> entry : record.getDefMap().entrySet()) {
            int value = entry.getValue() - 1;
            if (value < 0) {
                value = 0;
            }
            Float limit = 1.0f;
            if (value < GlobalConf.instance.getExpeditionKillPointDefRatio().size()) {
                limit = GlobalConf.instance.getExpeditionKillPointDefRatio().get(value);
            } else {
                limit = GlobalConf.instance.getExpeditionKillPointDefRatio().get(GlobalConf.instance.getExpeditionKillPointDefRatio().size() - 1);
            }
            map.put(entry.getKey(), limit);
        }
        return map;
    }

    /**
     * 新远征的杀敌积分计算
     */
    public float calcExpeditionKillSoliderRate(long userId, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders, float globalKillRate, Map<Integer, Integer> allDeathSoldiers, boolean battleInCity) {
        Set<Long> userTem = attackers.contains(userId) ? attackers : defenders;
        Set<Long> targetTem = attackers.contains(userId) ? defenders : attackers;
        int totalUserCount = userTem.size();
        // 计算出杀人比例
        int totalkillCount = 0;
        int userkillCount = 0;
        for (Long uid : userTem) {
            if (killSoliderMap.containsKey(uid)) {
                Map<Integer, Integer> soliders = killSoliderMap.get(uid);
                for (Integer countValue : soliders.values()) {
                    totalkillCount = totalkillCount + countValue;
                    if (uid == userId) {
                        userkillCount = userkillCount + countValue;
                    }
                }
            }
        }

        Map<Long, Float> cycleActivityKillRates = new HashMap<Long, Float>();
        if (battleInCity) {
            if (attackers.contains(userId)) {
                cycleActivityKillRates.putAll(this.getKillPointAtkRatio(userId));
            } else if (defenders.contains(userId)) {
                cycleActivityKillRates.putAll(this.getKillPointDefRatio(userId));
            }
        }

        // 对方所有被杀等级数量统计
        for (Long uid : targetTem) {
            Float userRate = 1.0f;
            if (cycleActivityKillRates.containsKey(uid)) {
                userRate = cycleActivityKillRates.get(uid);
            }
            if (deathSoliderMap.containsKey(uid)) {
                Map<Integer, Integer> soliders = deathSoliderMap.get(uid);
                for (Integer typeValue : soliders.keySet()) {
                    int soliderCount = new BigDecimal((double) soliders.get(typeValue)).multiply(new BigDecimal((double) userRate)).intValue();
                    LoggerService.debug("CycleGroupRank KillScoreManager.calcKillSoliderRate death attacker={} target={}  userRate={} sType={} count={} afterCount={}", userId, uid, userRate,
                            typeValue, soliders.get(typeValue), soliderCount);
                    if (allDeathSoldiers.containsKey(typeValue)) {
                        allDeathSoldiers.put(typeValue, allDeathSoldiers.get(typeValue) + soliderCount);
                    } else {
                        allDeathSoldiers.put(typeValue, soliderCount);
                    }
                }
            }
            // 对方所有被伤兵等级数量统计
            if (woundedSoliderMap.containsKey(uid)) {
                Map<Integer, Integer> soliders = woundedSoliderMap.get(uid);
                for (Integer typeValue : soliders.keySet()) {
                    int soliderCount = new BigDecimal((double) soliders.get(typeValue)).multiply(new BigDecimal((double) userRate)).intValue();
                    LoggerService.debug("CycleGroupRank KillScoreManager.calcKillSoliderRate wounded attacker={} target={}  userRate={} sType={} count={} afterCount={}", userId, uid, userRate,
                            typeValue, soliders.get(typeValue), soliderCount);
                    if (allDeathSoldiers.containsKey(typeValue)) {
                        allDeathSoldiers.put(typeValue, allDeathSoldiers.get(typeValue) + soliderCount);
                    } else {
                        allDeathSoldiers.put(typeValue, soliderCount);
                    }
                }
            }

        }
        double tvalue = totalkillCount == 0 ? 0 : new BigDecimal((double) userkillCount).divide(new BigDecimal((double) totalkillCount), 6, BigDecimal.ROUND_HALF_DOWN).doubleValue();
        // 根据比例算出所有对方被杀等级的数量
        for (Integer typeValue : allDeathSoldiers.keySet()) {
            if (allDeathSoldiers.containsKey(typeValue)) {
                allDeathSoldiers.put(typeValue, (int) (allDeathSoldiers.get(typeValue) * tvalue));
            }
        }
        float rate = (float) (1 + (totalUserCount - 1) * 0.06);
        if (rate > 2) {
            rate = 2;
        }
        rate = rate * globalKillRate;
        LoggerService.debug("user CycleGroupRankActManager recoder kill soldiers user={} rate={}/{} rate2= {} globalKillRate = {} ", userId, userkillCount, totalkillCount, rate, globalKillRate);
        return rate;
    }

}
