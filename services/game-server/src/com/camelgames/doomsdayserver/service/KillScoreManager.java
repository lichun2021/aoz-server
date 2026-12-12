package com.camelgames.doomsdayserver.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;

public class KillScoreManager {

    public static float calcKillSoliderRate(long userId, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders, float globalKillRate, Map<Integer, Integer> allDeathSoldiers, boolean isUserRateLimit) {
        Map<Long,Float> cycleActivityKillRates = new HashMap<Long,Float>();
        Map<String, Float> cycleActivityIpRates = Maps.newHashMap();
        Map<String, Float> cycleActivityDeviceIdRates = Maps.newHashMap();

        if(isUserRateLimit && attackers.contains(userId)){
            cycleActivityKillRates.putAll(CycleGroupRankActManager.instance.getKillPointRatio(userId));
            cycleActivityIpRates.putAll(CycleGroupRankActManager.instance.getKillPointIpRatio(userId));
            cycleActivityDeviceIdRates.putAll(CycleGroupRankActManager.instance.getKillPointDeviceIdRatio(userId));
        }
        return calcKillSoliderRate(userId, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, globalKillRate, allDeathSoldiers,
                isUserRateLimit, cycleActivityKillRates, cycleActivityIpRates, cycleActivityDeviceIdRates);
    }

    public static float calcKillSoliderRate(long userId, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders, float globalKillRate,
            Map<Integer, Integer> allDeathSoldiers, boolean isUserRateLimit, Map<Long, Float> cycleActivityKillRates, Map<String, Float> cycleActivityIpRates,
            Map<String, Float> cycleActivityDeviceIdRates) {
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

        // 对方所有被杀等级数量统计
        for (Long uid : targetTem) {
            Float userRate = 1.0f;
            if (cycleActivityKillRates.containsKey(uid)) {
                userRate = cycleActivityKillRates.get(uid);
            }
            String defIp = AccountExtService.instance.getUserIp(uid);
            if (!Strings.isNullOrEmpty(defIp) && cycleActivityIpRates.containsKey(defIp)) {
                userRate = Math.min(userRate, cycleActivityIpRates.get(defIp));
                LoggerService.debug("CycleGroupRank KillScoreManager.calcKillSoliderRate use ipRates! user={}, newRate={}, ip={}", uid, userRate, defIp);
            }
            String defDeviceId = AccountExtService.instance.getCurrentDeviceId(uid);
            if (!Strings.isNullOrEmpty(defDeviceId) && cycleActivityDeviceIdRates.containsKey(defDeviceId)) {
                userRate = Math.min(userRate, cycleActivityDeviceIdRates.get(defDeviceId));
                LoggerService.debug("CycleGroupRank KillScoreManager.calcKillSoliderRate use ipRates! user={}, newRate={}, defDeviceId={}", uid, userRate,
                        defDeviceId);
            }

            if (deathSoliderMap.containsKey(uid)) {
                Map<Integer, Integer> soliders = deathSoliderMap.get(uid);
                for (Integer typeValue : soliders.keySet()) {
                    int soliderCount = new BigDecimal((double) soliders.get(typeValue)).multiply(new BigDecimal((double) userRate)).intValue();
                    if (isUserRateLimit) {
                        LoggerService.debug(
                                "CycleGroupRank KillScoreManager.calcKillSoliderRate death attacker={} target={}  userRate={} sType={} count={} afterCount={}",
                                userId, uid, userRate, typeValue, soliders.get(typeValue), soliderCount);
                    }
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
                    if (isUserRateLimit) {
                        LoggerService.debug(
                                "CycleGroupRank KillScoreManager.calcKillSoliderRate wounded attacker={} target={}  userRate={} sType={} count={} afterCount={}",
                                userId, uid, userRate, typeValue, soliders.get(typeValue), soliderCount);
                    }
                    if (allDeathSoldiers.containsKey(typeValue)) {
                        allDeathSoldiers.put(typeValue, allDeathSoldiers.get(typeValue) + soliderCount);
                    } else {
                        allDeathSoldiers.put(typeValue, soliderCount);
                    }
                }
            }

        }
        double tvalue = totalkillCount == 0 ? 0
                : new BigDecimal((double) userkillCount).divide(new BigDecimal((double) totalkillCount), 6, BigDecimal.ROUND_HALF_DOWN).doubleValue();
        // 根据比例算出所有对方被杀等级的数量
        for (Integer typeValue : allDeathSoldiers.keySet()) {
            allDeathSoldiers.put(typeValue, (int) (allDeathSoldiers.get(typeValue) * tvalue));
        }
        float rate = (float) (1 + (totalUserCount - 1) * 0.06);
        if (rate > 2) {
            rate = 2;
        }
        rate = rate * globalKillRate;
        LoggerService.debug("user CycleGroupRankActManager recoder kill soldiers user={} rate={}/{} rate2= {} globalKillRate = {} ", userId, userkillCount,
                totalkillCount, rate, globalKillRate);
        return rate;
    }
    
    /**
     * 蛮荒的杀敌积分计算
     */
    public static float calcLegendKillSoliderRate(long userId, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders, float globalKillRate, Map<Integer, Integer> allDeathSoldiers, boolean isUserRateLimit) {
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
        if (isUserRateLimit && attackers.contains(userId)) {
            cycleActivityKillRates.putAll(CycleGroupRankActManager.instance.getKillPointRatio(userId));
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
                    if (isUserRateLimit) {
                        LoggerService.debug("CycleGroupRank KillScoreManager.calcKillSoliderRate death attacker={} target={}  userRate={} sType={} count={} afterCount={}", userId, uid, userRate,
                                typeValue, soliders.get(typeValue), soliderCount);
                    }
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
                    if (isUserRateLimit) {
                        LoggerService.debug("CycleGroupRank KillScoreManager.calcKillSoliderRate wounded attacker={} target={}  userRate={} sType={} count={} afterCount={}", userId, uid, userRate,
                                typeValue, soliders.get(typeValue), soliderCount);
                    }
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
    
    /**
     * 新远征的杀敌积分计算
     */
    public static float calcExpeditionKillSoliderRate(long userId, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders, float globalKillRate, Map<Integer, Integer> allDeathSoldiers, boolean isUserRateLimit) {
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
        if (isUserRateLimit && attackers.contains(userId)) {
            cycleActivityKillRates.putAll(CycleGroupRankActManager.instance.getKillPointRatio(userId));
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
                    if (isUserRateLimit) {
                        LoggerService.debug("CycleGroupRank KillScoreManager.calcKillSoliderRate death attacker={} target={}  userRate={} sType={} count={} afterCount={}", userId, uid, userRate,
                                typeValue, soliders.get(typeValue), soliderCount);
                    }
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
                    if (isUserRateLimit) {
                        LoggerService.debug("CycleGroupRank KillScoreManager.calcKillSoliderRate wounded attacker={} target={}  userRate={} sType={} count={} afterCount={}", userId, uid, userRate,
                                typeValue, soliders.get(typeValue), soliderCount);
                    }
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
    
    /**
     *	 吃鸡玩法的杀敌积分计算
     */
    public static float calcRoyalKillSoliderRate(long userId, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders, float globalKillRate, Map<Integer, Integer> allDeathSoldiers, boolean isUserRateLimit) {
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
        if (isUserRateLimit && attackers.contains(userId)) {
            cycleActivityKillRates.putAll(CycleGroupRankActManager.instance.getKillPointRatio(userId));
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
        return rate;
    }

    
    /**
     *地格争夺杀敌积分计算
     */
    public static float calcSurvivalKillSoliderRate(long userId, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders, float globalKillRate, Map<Integer, Integer> allDeathSoldiers, boolean isUserRateLimit) {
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
        if (isUserRateLimit && attackers.contains(userId)) {
            cycleActivityKillRates.putAll(CycleGroupRankActManager.instance.getKillPointRatio(userId));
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
                    if (isUserRateLimit) {
                        LoggerService.debug("CycleGroupRank KillScoreManager.calcKillSoliderRate death attacker={} target={}  userRate={} sType={} count={} afterCount={}", userId, uid, userRate,
                                typeValue, soliders.get(typeValue), soliderCount);
                    }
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
                    if (isUserRateLimit) {
                        LoggerService.debug("CycleGroupRank KillScoreManager.calcKillSoliderRate wounded attacker={} target={}  userRate={} sType={} count={} afterCount={}", userId, uid, userRate,
                                typeValue, soliders.get(typeValue), soliderCount);
                    }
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
