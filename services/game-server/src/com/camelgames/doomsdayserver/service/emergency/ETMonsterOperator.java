package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.EngineBattleType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingArmy;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingEffect;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingItem;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingNode;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingReport;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ETGraphConf;
import com.camelgames.doomsdayserver.configs.ETGraphConfManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.TrailTitanConf;
import com.camelgames.doomsdayserver.configs.TrailWarplaneConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewETBattleReport;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class ETMonsterOperator extends EmergencyTrainingNodeOperator {
    @Override
    public void challengeNode(Response response) {
        Assertion.isFalse(node.isPass() || (node.getSoldierMap().isEmpty() && node.getTitanConfigGid().size() == 0 && node.getWarplaneConfigGid() == 0),
                RPCErrorType.ErrorDataError, "user %d stage %d node %d monster is killed", node.getUserId(), node.getStageId(), node.getNodeId());
        UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(node.getUserId(), node.getActivityId());
        Assertion.isFalse(army.getSoldierMap().isEmpty(), RPCErrorType.ErrorDataError, "user %d has not enough soldier", node.getUserId());
        // checkTTemporaryEffect();
        BattleData battleData = createBattle();
        int now = Time.nowInt();
        RPCBattleFight.Response fightResponse = BattleService.instance.fight(battleData, 0);
        BattleData finalBattleData = fightResponse.finalBattleData;
        response.battle = battleData;
        response.attackerWin = finalBattleData.attackerWin;
        this.addBattleLog(response.attackerWin);
        ETBattleResult result = processBattle(battleData, finalBattleData, now);
        BattleReport battleReport = result.battleReport;
        int itemId = (node.getUseItem() != null && node.getUseItem().size() > 0) ? node.getUseItem().get(0).getId() : 0;
        UserEmergencyTrainingReport report = EmergencyTrainingActivityService.instance.createBattleReport(node.getUserId(), node.getActivityId(), node.getStageId(), node.getNodeId(), node.getStar(),
                result.isAttackerWin, result.survivedSoldierMap, result.woundedSoldierMap, result.deadSoldierMap, result.killSoldierMap, now, itemId, battleReport.getId());
        ViewETBattleReport view = new ViewETBattleReport();
        view.isWin = report.isWin();
        Map<Integer, Integer> joined = result.joinedSoldierMap.get(node.getUserId());
        Map<Integer, Integer> wounded = result.woundedSoldierMap.get(node.getUserId());
        Map<Integer, Integer> dead = result.deadSoldierMap.get(node.getUserId());
        Map<Integer, Integer> killed = result.killSoldierMap.get(node.getUserId());
        view.soldierPower = WarriorConfManager.getInstance().getWarriorPower(joined);
        view.soldierPop = WarriorConfManager.getInstance().getWarriorPopulation(joined);
        view.woundedPop = WarriorConfManager.getInstance().getWarriorPopulation(wounded);
        view.losePower = WarriorConfManager.getInstance().getWarriorPower(wounded) + WarriorConfManager.getInstance().getWarriorPower(dead);
        view.killEnemyPop = killed.values().stream().mapToInt(Integer::intValue).sum();
        view.playBackId = report.getPlayBackId();
        response.report = view;

        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(node.getActivityId());
        army = EmergencyTrainingArmyService.instance.findArmy(node.getUserId(), node.getActivityId());
        response.soldiers = GameUtility.convertMapToIntList(army.getSoldierMap());
        response.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
//        int finishTime = EmergencyTrainingArmyService.instance.calcFinishTime(army.getWoundedMap(), activityConf.getRecruitWarriorTimeRate());
//        response.finishCureTime = (int) ((army.getStartCureTime() + finishTime * Time.Second) / Time.Second);
//        response.minCureTime = Math.min(response.finishCureTime, (int) ((army.getStartCureTime() + activityConf.getCureCollectPopulation() * Time.Second) / Time.Second));
//        response.startCureTime = (int) (army.getStartCureTime() / Time.Second);
        node.setAttackWin(result.isAttackerWin);
        UserEmergencyTrainingEffect effect = EmergencyTrainingArmyService.instance.findEffect(node.getUserId(), node.getActivityId());
        if (effect != null) {
            effect.getTemporary().clear();
            EmergencyTrainingArmyService.instance.update(effect);
            ArrayList<Reward> useItemCopy = Lists.newArrayList(node.getUseItem());
            for (Reward reward : useItemCopy) {
                if (reward.getId() == GlobalType.etEnhanceEffect.id()) {
                    node.getUseItem().remove(reward);
                    EmergencyTrainingActivityService.instance.update(node);
                    UserInfo userInfo = AccountService.instance.getUserInfo(node.getUserId());
                    RewardService.getInstance().pay(userInfo, reward);
                    EmergencyTrainingActivityService.instance.log(node.getUserId(), GameEnums.EmergencyTrainingLog.USE_ITEM, null, node.getMid(), node.getNodeId(), reward.getId(), 1);
                    LoggerService.debug("user {} use item for enhance force. fight success. item gid {} level {}", node.getUserId(), reward.getId(), reward.getLevel());
                }
            }
        }
        if (!response.attackerWin || !getNodeConf().isEnd()) {
            EmergencyTrainingActivityManager.instance.updateCureSoldierTime(node.getUserId());
        }
    }

    private void checkTTemporaryEffect() {
        ArrayList<Reward> rewardsCopy = Lists.newArrayList(node.getUseItem());
        for (Reward reward : rewardsCopy) {
            if (reward.getId() == GlobalType.etEnhanceEffect.id()) {
                UserEmergencyTrainingItem item = EmergencyTrainingActivityService.instance.findItem(node.getUserId(), node.getActivityId(), reward.getId(), reward.getLevel());
                if (item != null && item.getCount() <= 0) {
                    UserEmergencyTrainingEffect effect = EmergencyTrainingArmyService.instance.findEffect(node.getUserId(), node.getActivityId());
                    if (effect != null) {
                        // 强化针剂道具分两步操作, 第二步操作时道具已经在别的点位使用了, 则挑战镜像之前要清空标记
                        effect.getTemporary().clear();
                        EmergencyTrainingArmyService.instance.update(effect);
                        node.getUseItem().remove(reward);
                        EmergencyTrainingActivityService.instance.update(node);
                        LoggerService.debug("user {} stage {} node {} clear temporary effect before fight.", node.getUserId(), node.getStageId(), node.getNodeId());
                    }
                }
            }
        }
    }

    @Override
    public boolean isPassed() {
        boolean isWin = node.isAttackWin();
        if (isWin) {
            EmergencyTrainingActivityService.instance.log(node.getUserId(), GameEnums.EmergencyTrainingLog.KILL_MONSTER, null, node.getMid(), 0, 0, 1);
        }
        return isWin;
    }

    private Map<Long, Map<Integer, Integer>> processKilledSoldiersPopInBattle(Map<Long, Map<Integer, List<Double>>> scores, Set<Long> attackers,
                                                                              Map<Long, Map<Integer, Integer>> woundedSoliderMap,
                                                                              Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        Map<Long, Map<Integer, Integer>> killMap = computeKillSoldierMap(scores, 2);
        int attackerTotalKill = 0;
        int defenderTotalKill = 0;
        {
            int[] totalKills = new int[2];
            computeTotalKill(attackers, killMap, totalKills);
            attackerTotalKill = totalKills[0];
            defenderTotalKill = totalKills[1];
        }

        int attackerFinalTotalKill = 0;
        int defenderFinalTotalKill = 0;
        {
            int[] totalKills = new int[2];
            computeTotalLossPop(attackers, woundedSoliderMap, totalKills);
            computeTotalLossPop(attackers, deathSoliderMap, totalKills);
            attackerFinalTotalKill = totalKills[1];
            defenderFinalTotalKill = totalKills[0];
        }

        adjustKilledSoldierMap(killMap, attackers, attackerTotalKill, defenderTotalKill, attackerFinalTotalKill, defenderFinalTotalKill);
        return killMap;
    }

    private Map<Long, Map<Integer, Integer>> processKilledSoldiersInBattle(Map<Long, Map<Integer, List<Double>>> scores, Set<Long> attackers,
                                                                           Map<Long, Map<Integer, Integer>> woundedSoliderMap,
                                                                           Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        Map<Long, Map<Integer, Integer>> killMap = computeKillSoldierMap(scores, 0);
        int attackerTotalKill = 0;
        int defenderTotalKill = 0;
        {
            int[] totalKills = new int[2];
            computeTotalKill(attackers, killMap, totalKills);
            attackerTotalKill = totalKills[0];
            defenderTotalKill = totalKills[1];
        }

        int attackerFinalTotalKill = 0;
        int defenderFinalTotalKill = 0;
        {
            int[] totalKills = new int[2];
            computeTotalLoss(attackers, woundedSoliderMap, totalKills);
            computeTotalLoss(attackers, deathSoliderMap, totalKills);
            attackerFinalTotalKill = totalKills[1];
            defenderFinalTotalKill = totalKills[0];
        }

        adjustKilledSoldierMap(killMap, attackers, attackerTotalKill, defenderTotalKill, attackerFinalTotalKill, defenderFinalTotalKill);
        return killMap;
    }

    private Map<Long, Map<Integer, Integer>> computeKillSoldierMap(Map<Long, Map<Integer, List<Double>>> scores, int index) {
        Map<Long, Map<Integer, Integer>> killMap = Maps.newHashMap();
        for (Entry<Long, Map<Integer, List<Double>>> entry : scores.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, List<Double>> scoresMap = entry.getValue();
            Map<Integer, Integer> killedScores = new HashMap<Integer, Integer>();
            for (Entry<Integer, List<Double>> scoreItem : scoresMap.entrySet()) {
                Integer score = scoreItem.getValue().get(index).intValue();
                killedScores.put(scoreItem.getKey(), score);
            }
            killMap.put(userId, killedScores);
        }
        return killMap;
    }

    private void computeTotalKill(Set<Long> attackers, Map<Long, Map<Integer, Integer>> statMap, int[] totalKills) {
        for (Entry<Long, Map<Integer, Integer>> entry : statMap.entrySet()) {
            Long userId = entry.getKey();
            if (attackers.contains(userId)) {
                for (int count : entry.getValue().values()) {
                    totalKills[0] += count;
                }
            } else {
                for (int count : entry.getValue().values()) {
                    totalKills[1] += count;
                }
            }
        }
    }

    private void adjustKilledSoldierMap(Map<Long, Map<Integer, Integer>> killMap, Set<Long> attackers, int attackerTotalKill, int defenderTotalKill,
                                        int attackerFinalTotalKill, int defenderFinalTotalKill) {
        float attackerKillRate = attackerTotalKill == 0 ? 0 : ((float) attackerFinalTotalKill) / attackerTotalKill;
        float defenderKillRate = defenderTotalKill == 0 ? 0 : ((float) defenderFinalTotalKill) / defenderTotalKill;

        Entry<Integer, Integer> firstAttackSoldierItem = null;
        Entry<Integer, Integer> firstDefenceSoldierItem = null;
        int remainAttackerKill = attackerFinalTotalKill;
        int remainDefencerKill = defenderFinalTotalKill;
        for (Entry<Long, Map<Integer, Integer>> entry : killMap.entrySet()) {
            long userId = entry.getKey();
            boolean isAttacker = attackers.contains(userId);
            for (Entry<Integer, Integer> soldierItem : entry.getValue().entrySet()) {
                if (isAttacker) {
                    int newValue = Math.round(soldierItem.getValue() * attackerKillRate);
                    if (newValue > remainAttackerKill) {
                        newValue = remainAttackerKill;
                    }
                    soldierItem.setValue(newValue);
                    remainAttackerKill -= newValue;

                    if (firstAttackSoldierItem == null) {
                        firstAttackSoldierItem = soldierItem;
                    }
                } else {
                    int newValue = Math.round(soldierItem.getValue() * defenderKillRate);
                    if (newValue > remainDefencerKill) {
                        newValue = remainDefencerKill;
                    }
                    soldierItem.setValue(newValue);
                    remainDefencerKill -= newValue;

                    if (firstDefenceSoldierItem == null) {
                        firstDefenceSoldierItem = soldierItem;
                    }
                }
            }
        }
        if (firstAttackSoldierItem != null && remainAttackerKill > 0) {
            firstAttackSoldierItem.setValue(firstAttackSoldierItem.getValue() + remainAttackerKill);
        }

        if (firstDefenceSoldierItem != null && remainDefencerKill > 0) {
            firstDefenceSoldierItem.setValue(firstDefenceSoldierItem.getValue() + remainDefencerKill);
        }
    }

    private void computeTotalLoss(Set<Long> attackers, Map<Long, Map<Integer, Integer>> statMap, int[] totalKills) {
        for (Entry<Long, Map<Integer, Integer>> entry : statMap.entrySet()) {
            Long userId = entry.getKey();
            if (attackers.contains(userId)) {
                totalKills[0] += WarriorConfManager.getInstance().getWarriorCount(entry.getValue());
            } else {
                totalKills[1] += WarriorConfManager.getInstance().getWarriorCount(entry.getValue());
            }
        }
    }

    private void computeTotalLossPop(Set<Long> attackers, Map<Long, Map<Integer, Integer>> statMap, int[] totalKills) {
        for (Entry<Long, Map<Integer, Integer>> entry : statMap.entrySet()) {
            Long userId = entry.getKey();
            if (attackers.contains(userId)) {
                totalKills[0] += WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue());
            } else {
                totalKills[1] += WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue());
            }
        }
    }

    private ETBattleResult processBattle(BattleData battleData, BattleData finalBattleData, int startTime) {
        BattleReport battleReport = saveBattleReport(battleData, startTime);
        Long attacker = finalBattleData.attacker;
        Long defender = finalBattleData.defender;
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> deadSoliderMap = Maps.newHashMap();
        boolean isAttackerWin = finalBattleData.attackerWin;
        Map<Long, Map<Integer, Integer>> fallSoldierMap = computeFallSoldierMap(finalBattleData.scores);
        Map<Long, Map<Integer, Integer>> joinSoliderMap = Maps.newHashMap();
        for (BattleTroopData troopData : finalBattleData.joinedTroopDataList) {
            Map<Integer, Integer> soldierMap = new HashMap<>();
            for (BattleTroopWarriorData wd : troopData.warriors) {
                for (Map.Entry<Integer, Double> soldierEntry : wd.soldiers.entrySet()) {
                    GameUtility.add(soldierMap, soldierEntry.getKey(), soldierEntry.getValue().intValue());
                }
                joinSoliderMap.put(troopData.userId, soldierMap);
            }
        }
        int attackerPower = 0;
        int defenderPower = 0;
        for (Entry<Long, Map<Integer, Integer>> entry : joinSoliderMap.entrySet()) {
            if (entry.getKey() == attacker.longValue()) {
                attackerPower += WarriorConfManager.getInstance().getWarriorPower(entry.getValue());
            } else {
                defenderPower += WarriorConfManager.getInstance().getWarriorPower(entry.getValue());
            }
        }
        double powerRate = defenderPower > attackerPower ? attackerPower * 1.0 / defenderPower : defenderPower * 1.0 / attackerPower;
        processSoldiersInBattle(powerRate, fallSoldierMap, joinSoliderMap, survivedSoldierMap, woundedSoliderMap, deadSoliderMap);
        LoggerService.debug("ETMonsterOperator processBattle joinSoliderMap {}", joinSoliderMap);
        LoggerService.debug("ETMonsterOperator processBattle fallSoldierMap {}", fallSoldierMap);
        LoggerService.debug("ETMonsterOperator processBattle survivedSoldierMap {}", survivedSoldierMap);
        LoggerService.debug("ETMonsterOperator processBattle woundedSoliderMap {}", woundedSoliderMap);
        LoggerService.debug("ETMonsterOperator processBattle deadSoliderMap {}", deadSoliderMap);
        Set<Long> attackers = new HashSet<>();
        attackers.add(attacker);
        Map<Long, Map<Integer, Integer>> killSoliderMap = processKilledSoldiersInBattle(finalBattleData.scores, Sets.newHashSet(attacker), woundedSoliderMap, deadSoliderMap);
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = processKilledSoldiersPopInBattle(finalBattleData.scores, Sets.newHashSet(attacker), woundedSoliderMap, deadSoliderMap);
        if (isAttackerWin) {
            node.clearSoldiers();
            EmergencyTrainingActivityService.instance.update(node);
        }
//        UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(node.getUserId(), node.getActivityId());
//        LoggerService.debug("ETMonsterOperator processBattle killSoliderMap {}", killSoliderMap);
//        LoggerService.debug("ETMonsterOperator processBattle killSoldierPopMap {}", killSoldierPopMap);
//        for (Entry<Long, Map<Integer, Integer>> entry : survivedSoldierMap.entrySet()) {
//            long userId = entry.getKey();
//            Map<Integer, Integer> soldiers = entry.getValue();
//            if (userId > 0) {
//                army.setSoldierMap(soldiers);
//            } else {
//                if (isAttackerWin) {
//                    node.clearSoldiers();
//                } else {
//                    node.setSoldierMap(soldiers);
//                }
//            }
//        }
//        for (Entry<Long, Map<Integer, Integer>> entry : woundedSoliderMap.entrySet()) {
//            long userId = entry.getKey();
//            Map<Integer, Integer> wounded = entry.getValue();
//            if (userId > 0) {
//                army.addWoundeds(wounded);
//            }
//        }
//        EmergencyTrainingArmyService.instance.update(army);
//        EmergencyTrainingActivityService.instance.update(node);
        return new ETBattleResult(finalBattleData, isAttackerWin, attacker, defender, battleReport, joinSoliderMap, survivedSoldierMap, woundedSoliderMap, deadSoliderMap, killSoldierPopMap);
    }

    private void processSoldiersInBattle(double powerRate, Map<Long, Map<Integer, Integer>> allFallSoldierMap, /*战斗引擎死兵*/
                                         Map<Long, Map<Integer, Integer>> joinSoliderMap, Map<Long, Map<Integer, Integer>> allSurviveSoldierMap,
                                         Map<Long, Map<Integer, Integer>> allWoundedSoldierMap, Map<Long, Map<Integer, Integer>> allDeadSoldierMap) {
        EmergencyTrainingActivityConf conf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        double lostRate = conf.getTrailLostRate() / ConstantConfig.base_percent_value;
        double surviveRate = Math.max(0, (Math.pow(powerRate, 0.5) - 0.1) * 0.6);
        surviveRate = Math.max(surviveRate, 1 - lostRate);
        double woundRateInScene = conf.getTrailWoundRate() / ConstantConfig.base_percent_value;
        woundRateInScene = Math.min(1, woundRateInScene);
        for (Entry<Long, Map<Integer, Integer>> entry : joinSoliderMap.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, Integer> userSoldiers = entry.getValue();
            Map<Integer, Integer> survivedSoldiers = allSurviveSoldierMap.computeIfAbsent(userId, k -> new HashMap<>());
            for (Entry<Integer, Integer> entry1 : userSoldiers.entrySet()) {
                int gid = entry1.getKey();
                int survive = entry1.getValue();
                survivedSoldiers.put(gid, survive);
            }
        }
        for (long userId : allFallSoldierMap.keySet()) {
            Map<Integer, Integer> survivedSoldiers = allSurviveSoldierMap.computeIfAbsent(userId, k -> new HashMap<>());
            Map<Integer, Integer> woundedSoldiers = allWoundedSoldierMap.computeIfAbsent(userId, k -> new HashMap<>());
            Map<Integer, Integer> deadSoldiers = allDeadSoldierMap.computeIfAbsent(userId, k -> new HashMap<>());
            Map<Integer, Integer> fallSoldiers = allFallSoldierMap.getOrDefault(userId, new HashMap<>());
            double realSurviveRate = userId > 0 ? surviveRate : 0;
            double realWoundRateInScene = userId > 0 ? woundRateInScene : 0;
            for (Entry<Integer, Integer> fallEntry : fallSoldiers.entrySet()) {
                int gid = fallEntry.getKey();
                int dead = fallEntry.getValue();
                int survive = survivedSoldiers.get(gid);
                if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
                    survivedSoldiers.put(gid, survive);
                } else {
                    survive -= dead;
                    int surviveAdd = (int) (dead * realSurviveRate);
                    survive += surviveAdd;
                    dead -= surviveAdd; // 基数值

                    int woundedCount = (int) (dead * realWoundRateInScene); // 伤兵
                    dead -= woundedCount; // 最终死亡值
                    survivedSoldiers.put(gid, survive);
                    woundedSoldiers.put(gid, woundedCount);
                    deadSoldiers.put(gid, dead);
                }
            }
        }
    }

    private Map<Long, Map<Integer, Integer>> computeFallSoldierMap(Map<Long, Map<Integer, List<Double>>> scores) {
        Map<Long, Map<Integer, Integer>> r = Maps.newHashMap();
        for (Entry<Long, Map<Integer, List<Double>>> entry : scores.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, Integer> gidAndLoss = Maps.newHashMap();
            for (Entry<Integer, List<Double>> gidAndStats : entry.getValue().entrySet()) {
                int gid = gidAndStats.getKey();
                //加一个很小的数值主要是处理数值精度问题，例如用户有100个士兵，损失可能是100.0000000000001，经过ceil有可能得到101
                int loss = (int) Math.ceil(gidAndStats.getValue().get(1) - 0.000001f);
                gidAndLoss.put(gid, loss);
            }
            r.put(userId, gidAndLoss);
        }
        return r;
    }

    private BattleReport saveBattleReport(BattleData battleData, int startTime) {
        BattleReport battleReport = new BattleReport();
        battleReport.setNodeId(-1L);
        battleReport.setStartTime(startTime);
        battleReport.setEndTime(Time.nowInt());
        try {
            battleReport.setData(MyMessagePack.getInstance().write(battleData));
        } catch (IOException e) {
            throw RPCExceptions.unknow(e);
        }
        EmergencyTrainingActivityService.instance.create(battleReport);
        return battleReport;
    }

    private void addBattleLog(boolean isWin) {
        try {
            RewardLog log = new RewardLog(node.getStageId(), node.getNodeId(), 0, String.valueOf(isWin));
            log.setLogName("et_monster_fight_log");
            RequestContext.addRewardLog(node.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add emergency training monster fight error!");
        }
    }

    private BattleData createBattle() {
        BattleData battleData = new BattleData();
        battleData.attacker = node.getUserId();
        battleData.defender = UserInfo.ET_MONSTER;
        BattleTroopData userTroop = EmergencyTrainingArmyService.instance.createUserTroop(node.getUserId(), node.getActivityId());
        battleData.marchingTroops.add(userTroop);
        BattleTroopData monsterTroop = createMonster();
        battleData.marchingTroops.add(monsterTroop);
        battleData.users.put(monsterTroop.userView.id, monsterTroop.userView);
        battleData.users.put(node.getUserId(), userTroop.userView);
        battleData.setArmySourceId();
        battleData.id = node.getUserId();
        battleData.battleType = EngineBattleType.crossMine.id();
        return battleData;
    }

    private BattleTroopData createMonster() {
        ETNodeConf nodeConf = getNodeConf();
        Map<Integer, Integer> soldierMap = Maps.newHashMap(node.getSoldierMap());
        List<Integer> titanGids = node.getTitanConfigGid();
        Map<Integer, List<Integer>> titanBattleInfo = new HashMap<>();
        Map<Integer, Integer> battleTech = new HashMap<>(node.getEffects());
        if (nodeConf.hasChildren()) {
            List<UserEmergencyTrainingNode> nodes = EmergencyTrainingActivityService.instance.findNodes(node.getUserId(), node.getActivityId(), node.getStageId());
            List<Integer> passed = EmergencyTrainingActivityService.instance.getPassNodeId(nodes, node.getStageId());
            ETGraphConf graphConf = ETGraphConfManager.instance.getGraphConfMap().get(node.getMid());
            for (int nodeId : nodeConf.getChildren()) {
                if (!passed.contains(nodeId)) {
                    ETNodeConf cConf = graphConf.getGraphs().get(nodeId);
                    int buffGid = cConf.getChildBuffId();
                    if (ConfigManager.getInstance().getTrailBuffGroupConfMap().containsKey(buffGid)) {
                        battleTech = GameUtility.add(battleTech, GameUtility.convertIntListToMap(ConfigManager.getInstance().getTrailBuffGroupConfMap().get(buffGid).getEffect()));
                    }
                }
            }
        }
        for (int gid : titanGids) {
            TrailTitanConf conf = ConfigManager.getInstance().getTitanConf(gid);
            if (conf != null) {
                soldierMap.put(conf.getGid(), 1);
                titanBattleInfo.put(conf.getTypeId(), TitanService.instance.getTitanBattleInfo(conf.getTypeId(), conf.getStage() - 1, conf.getSkillLevel() - 1, conf.getEquipSkillLevel() - 1));
                battleTech = GameUtility.add(battleTech, TitanService.instance.getTitanEffect(conf.getTypeId(), conf.getStage() - 1, conf.getSkillLevel() - 1, conf.getEquipPartLevel() - 1));
            }
        }
        List<Integer> fighterBattleInfo = new ArrayList<>();
        Integer fighterAdvanceLevel = null;
        TrailWarplaneConf conf = ConfigManager.getInstance().getTrailWarplaneConf(node.getWarplaneConfigGid());
        if (conf != null) {
            soldierMap.put(conf.getGid(), 1);
            fighterBattleInfo = FighterService.instance.getFighterSkillEffect(conf.getStage() - 1, conf.getSkillLevel() - 1);
            fighterAdvanceLevel = Math.min((conf.getStage() - 1) / 10, 7);
            battleTech = GameUtility.add(battleTech, FighterService.instance.getFighterEffects(conf.getGid(), conf.getStage() - 1, conf.getSkillLevel() - 1));
        }
        TroopFormation formation = new TroopFormation(UserInfo.ET_MONSTER, soldierMap);
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = TroopInfo.NPC_TROOP_ID;
        troopData.userId = UserInfo.ET_MONSTER;
        troopData.armyId = -1;
        troopData.armySourceId = UserInfo.ET_MONSTER;
        troopData.arriveTime = 0;
        troopData.arriveFrame = 0;
        ViewUserSimple userView = new ViewUserSimple();

        userView.id = UserInfo.ET_MONSTER;
        if (nodeConf.isEnd()) {
            userView.name = "0";
        } else {
            userView.name = node.getStar() + "";
        }
        userView.x = 0;
        userView.y = 0;
        userView.armySourceId = UserInfo.ET_MONSTER;
        troopData.userView = userView;
        userView.titanBattleInfo = GameUtility.convertTitanBattleInfoToList(titanBattleInfo);
        userView.fighterBattleInfo = fighterBattleInfo;
        if (fighterAdvanceLevel != null) {
            userView.fighterAdvanceLevel = fighterAdvanceLevel;
        }
        userView.battleTechs = GameUtility.convertMapToIntList(TechEffectType.convertGlobalEffects(battleTech));
        formation.buildData(troopData, BattleFieldPosition.top);
        return troopData;
    }

}
