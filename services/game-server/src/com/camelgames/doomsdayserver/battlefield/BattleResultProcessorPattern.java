package com.camelgames.doomsdayserver.battlefield;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public abstract class BattleResultProcessorPattern {
    /**
     * 根据业务处理battleResult实现
     * 
     * @param result
     */
    public abstract BattleFieldBattleResult processBattleResult(BattlefieldNodeBattle battle);

    /**
     * 伤兵处理
     * 
     * @param result
     */
    protected abstract void processWoundedSoldiers(long userId, Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deatSoldiers);

    // 根据业务进行额外处理
    abstract protected void processTroopUnitAfterBattle(BattleFieldBattleResult result);

    protected DefaultBattleLogic battleLogic;

    final protected BattleFieldBattleResult createGeneralBattleResult(BattlefieldNodeBattle battle) {
        BattleData battleData = battle.getFinalBattleData();
        BattleFieldMapNode mapNode = battleLogic.getWriteNode(battle.getNodeId());
        if (mapNode == null) {
            // 节点已经被删除,表明war已经结束了
            return null;
        }
        mapNode.setInBattle(false);
        mapNode.needSync();
        mapNode.update();

        List<Long> userIds = new ArrayList<Long>();
        Set<Long> retreatUserIds = Sets.newHashSet();
        Set<Long> attackers = Sets.newHashSet();
        Set<Long> defenders = Sets.newHashSet();
        
        // 剩余兵处理
        Map<Long, Map<Integer, Integer>> fallSoldierMap = computeFallSoldierMap(battleData.scores);
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = new HashMap<Long, Map<Integer, Integer>>();
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> deadSoldierMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> killSoliderMap = Maps.newHashMap();
        boolean isAttackerWin = battleData.attackerWin;
//                calcSurvivedSoldierMap(battle, mapNode, survivedSoldierMap);

        ArrayList<BattleUnit> allTroops = new ArrayList<BattleUnit>();

        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            long userId = troopData.userId;
            BattleUnit troop = battleLogic.getBattleUnit(troopData.troopId);
            troop.setTroopStatus(TroopStatus.stay);
            battleLogic.updateTroopUnit(troop);
            allTroops.add(troop);
            if (!userIds.contains(userId)) {
                userIds.add(userId);
                if (battleLogic.isEnemy(mapNode, userId)) {
                    attackers.add(userId);
                } else {
                    defenders.add(userId);
                }
            }
        }

        for (long userId : battleData.retreatedUserSoldiers.keySet()) {
            retreatUserIds.add(userId);
        }

        // 计算伤损情况
        processTroopsInBattle(allTroops,  fallSoldierMap, survivedSoldierMap, mapNode, woundedSoliderMap, deadSoldierMap, attackers, battle);

        killSoliderMap = processKilledSoldiersInBattle(battle, attackers, woundedSoliderMap, deadSoldierMap);
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = processKilledSoldiersPopInBattle(battle, attackers, woundedSoliderMap, deadSoldierMap);
        // 计算战斗中用户击杀数据

        BattleFieldBattleResult result = new BattleFieldBattleResult(mapNode, battle, isAttackerWin, allTroops, userIds, attackers, defenders, null, null, null, survivedSoldierMap, woundedSoliderMap,
                deadSoldierMap, killSoliderMap,killSoldierPopMap, retreatUserIds, null);
        // 计算各军队的杀敌情况
        result.userKilledSoldierMap = calcUserKillSoliderMap(result.killSoliderMap, result.deathSoliderMap, result.woundedSoliderMap, result.attackers, result.defenders);
        processTroopUnitAfterBattle(result);
        battle.delete();
        return result;
    }

    private Map<Long, Map<Integer, Integer>> calcUserKillSoliderMap(Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders) {
        try {

            Map<Long, Integer> userKillTotalCountMap = new HashMap<Long, Integer>();

            int attackerKillTotalCount = 0;
            int defencerTotalKillCount = 0;
            for (Long userId : killSoliderMap.keySet()) {
                int totalUserCount = getMapValueSum(killSoliderMap.get(userId));
                userKillTotalCountMap.put(userId, totalUserCount);
                if (attackers.contains(userId)) {
                    attackerKillTotalCount += totalUserCount;
                } else {
                    defencerTotalKillCount += totalUserCount;
                }
            }

            Map<Integer, Integer> defencerDeadSoldierMap = new HashMap<Integer, Integer>();
            Map<Integer, Integer> attackerDeadSoldierMap = new HashMap<Integer, Integer>();

            for (Long userId : attackers) {
                if (deathSoliderMap.containsKey(userId)) {
                    attackerDeadSoldierMap = GameUtility.add(attackerDeadSoldierMap, deathSoliderMap.get(userId));
                }

                if (woundedSoliderMap.containsKey(userId)) {
                    attackerDeadSoldierMap = GameUtility.add(attackerDeadSoldierMap, woundedSoliderMap.get(userId));
                }
            }

            for (Long userId : defenders) {
                if (deathSoliderMap.containsKey(userId)) {
                    defencerDeadSoldierMap = GameUtility.add(defencerDeadSoldierMap, deathSoliderMap.get(userId));
                }

                if (woundedSoliderMap.containsKey(userId)) {
                    defencerDeadSoldierMap = GameUtility.add(defencerDeadSoldierMap, woundedSoliderMap.get(userId));
                }
            }

            Map<Long, Map<Integer, Integer>> retMap = new HashMap<Long, Map<Integer, Integer>>();
            for (Long userId : userKillTotalCountMap.keySet()) {
                // 计算出杀人比例
                // 对方所有被杀等级数量统计
                double tvalue = 0;
                // userId击杀的敌方数据
                Map<Integer, Integer> allOppDeathSoldierMap = null;
                if (attackers.contains(userId)) {
                    int userkillCount = userKillTotalCountMap.get(userId);
                    tvalue = attackerKillTotalCount == 0 ? 0 : new BigDecimal((double) userkillCount).divide(new BigDecimal((double) attackerKillTotalCount), 6, BigDecimal.ROUND_HALF_DOWN)
                            .doubleValue();
                    allOppDeathSoldierMap = defencerDeadSoldierMap;
                } else {
                    int userkillCount = userKillTotalCountMap.get(userId);
                    tvalue = defencerTotalKillCount == 0 ? 0 : new BigDecimal((double) userkillCount).divide(new BigDecimal((double) defencerTotalKillCount), 6, BigDecimal.ROUND_HALF_DOWN)
                            .doubleValue();
                    allOppDeathSoldierMap = attackerDeadSoldierMap;
                }

                if (tvalue > 0) {
                    tvalue = tvalue > 1 ? 1 : tvalue;
                    Map<Integer, Integer> userCalcMap = new HashMap<Integer, Integer>();
                    for (Integer typeValue : allOppDeathSoldierMap.keySet()) {
                        userCalcMap.put(typeValue, (int) Math.round((allOppDeathSoldierMap.get(typeValue) * tvalue)));
                    }
                    retMap.put(userId, userCalcMap);
                }
                LoggerService.debug("calcUserKillSoliderMapResult-tvalue isAttacker:{},tvalue:{},userId:{} ", attackers.contains(userId), tvalue, userId);
            }
            LoggerService.debug("calcUserKillSoliderMapResult killedMap:{},deathMap:{},woudedMap:{},attackDeath:{},defenceDeath:{},retMap:{}", killSoliderMap, deathSoliderMap, woundedSoliderMap,
                    attackerDeadSoldierMap, defencerDeadSoldierMap, retMap);
            return retMap;
        } catch (Exception e) {
            LoggerService.error("recordKillSolider  error.", e);
            return new HashMap<Long, Map<Integer, Integer>>();
        }
    }

    private int getMapValueSum(Map<Integer, Integer> map) {
        int ret = 0;
        for (Integer c : map.values()) {
            ret += c;
        }
        return ret;
    }

    
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersInBattle(BattlefieldNodeBattle battle, Set<Long> attackers,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        Map<Long, Map<Integer, Integer>> killMap = getKillMapFromScore(attackers, battle.getFinalBattleData().scores, 0);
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
    
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersPopInBattle(BattlefieldNodeBattle battle, Set<Long> attackers, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        Map<Long, Map<Integer, Integer>> killMap = getKillMapFromScore(attackers, battle.getFinalBattleData().scores, 2);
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
    
    private Map<Long, Map<Integer, Integer>> getKillMapFromScore(Set<Long> attackers, Map<Long, Map<Integer, List<Double>>> scores, int index) {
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

    private void processTroopsInBattle(List<BattleUnit> allTroops,Map<Long, Map<Integer, Integer>> fallSoldiers, Map<Long, Map<Integer, Integer>> allSurvivedSoldiers, BattleFieldMapNode mapNode,
            Map<Long, Map<Integer, Integer>> allWoundedSolider, Map<Long, Map<Integer, Integer>> allDeadSolider, Set<Long> attackers, BattlefieldNodeBattle battle) {
        Map<Long, Map<Integer, Integer>> allUserSoldiers = new LinkedHashMap<Long, Map<Integer, Integer>>();
        int attackerPower = 0;
        int defenderPower = 0;
        for (BattleUnit troopInfo : allTroops) {
            Map<Integer, Integer> soldiers = allUserSoldiers.get(troopInfo.getUserId());
            Map<Integer, Integer> soldiers2 = troopInfo.getSoldiers();
            soldiers = GameUtility.add(soldiers, soldiers2);
            allUserSoldiers.put(troopInfo.getUserId(), soldiers);
        }
        
        allSurvivedSoldiers.clear();
        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            long userId = entry.getKey();
            allSurvivedSoldiers.put(userId, GameUtility.dec(entry.getValue(), fallSoldiers.get(userId)));
        }
        
        
        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            if (attackers.contains(entry.getKey())) {
                attackerPower += WarriorConfManager.getInstance().getWarriorPower(entry.getValue());
            } else {
                defenderPower += WarriorConfManager.getInstance().getWarriorPower(entry.getValue());
            }
        }
        double powerRate = defenderPower > attackerPower ? attackerPower * 1.0 / defenderPower : defenderPower * 1.0 / attackerPower;
        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            Map<Integer, Integer> userSoldiers = entry.getValue();

            Map<Integer, Integer> survivedSoldiers = allSurvivedSoldiers.get(entry.getKey());
            if (survivedSoldiers == null) {
                survivedSoldiers = new HashMap<Integer, Integer>();
                allSurvivedSoldiers.put(entry.getKey(), survivedSoldiers);
            }

            Map<Integer, Integer> woundedSoldiers = allWoundedSolider.get(entry.getKey());
            if (woundedSoldiers == null) {
                woundedSoldiers = new HashMap<Integer, Integer>();
                allWoundedSolider.put(entry.getKey(), woundedSoldiers);
            }

            Map<Integer, Integer> deadSoldiers = allDeadSolider.get(entry.getKey());
            if (deadSoldiers == null) {
                deadSoldiers = Maps.newHashMap();
                allDeadSolider.put(entry.getKey(), deadSoldiers);
            }

            processSoldiersInBattle(entry.getKey(), userSoldiers, survivedSoldiers, mapNode, woundedSoldiers, deadSoldiers, powerRate, attackers, battle);
            processMonsterInBattle(entry.getKey(), userSoldiers, survivedSoldiers, mapNode, deadSoldiers, battle);
        }

    }

    // 当前只处理Npc的军队
    private void processMonsterInBattle(long userId, Map<Integer, Integer> userSoldiers, Map<Integer, Integer> survivedSoldiers, BattleFieldMapNode mapNode, Map<Integer, Integer> deadSoldiers,
            BattlefieldNodeBattle battle) {
        if (userId != UserInfo.NPC_USER) {
            return;
        }

        for (Integer gid : userSoldiers.keySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
            if (conf.isMonster()) {
                int totalCount = userSoldiers.get(gid);
                int surviveCount = survivedSoldiers.containsKey(gid) ? survivedSoldiers.get(gid) : 0;
                int deadCount = totalCount - surviveCount;
                deadSoldiers.put(gid, deadCount);
            }
        }

    }

    public static int getWarriorSurviveCount(int gid, double doubleCount) {
        WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(gid);
        int retIntCount = 0;
        if (wConf.isMonster()) {
            retIntCount = (int) (doubleCount * wConf.getHp());
        } else {
            retIntCount = (int) Math.ceil(doubleCount);
        }
        return retIntCount;
    }

    private boolean calcSurvivedSoldierMap(BattlefieldNodeBattle battle, BattleFieldMapNode mapNode, Map<Long, Map<Integer, Integer>> survivedSoldierMap) {
        BattleData battleData = battle.getFinalBattleData();
        boolean isAttackWin = false;
//        for (BattleArmyData armyData : battleData.snapData.armies) {
//            for (BattleWarriorData warriorData : armyData.warriors) {
//                for (Entry<Long, Map<Integer, Double>> entry : warriorData.soldiers.entrySet()) {
//                    long userId = entry.getKey();
//                    boolean isEnemy = battleLogic.isEnemy(mapNode, userId);
//                    for (Entry<Integer, Double> entry2 : entry.getValue().entrySet()) {
//                        int gid = entry2.getKey();
//                        int count = getWarriorSurviveCount(gid, entry2.getValue());
//                        addSoldier(survivedSoldierMap, userId, gid, count);
//                        if (isEnemy && count > 0) {
//                            isAttackWin = true;
//                        }
//                    }
//                }
//            }
//        }
//        for (BattleTroopData troopData : battleData.enteringTroops) {
//            long userId = troopData.userId;
//            boolean isEnemy = battleLogic.isEnemy(mapNode, userId);
//            for (BattleTroopWarriorData warriorData : troopData.warriors) {
//                for (Entry<Integer, Double> entry : warriorData.soldiers.entrySet()) {
//                    int gid = entry.getKey();
//                    int count = getWarriorSurviveCount(gid, entry.getValue());
//
//                    addSoldier(survivedSoldierMap, userId, gid, count);
//                    if (isEnemy && count > 0) {
//                        isAttackWin = true;
//                    }
//                }
//            }
//        }

        // 怪物不能撤退,没有做处理
//        for (long userId : battleData.retreatedUserSoldiers.keySet()) {
//            Map<Integer, Integer> soldiers = battleData.retreatedUserSoldiers.get(userId);
//            for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
//                addSoldier(survivedSoldierMap, userId, entry.getKey(), entry.getValue());
//            }
//        }
        return isAttackWin;
    }

    private void addSoldier(Map<Long, Map<Integer, Integer>> soldiers, long userId, int type, int count) {
        Map<Integer, Integer> userSoldiers = soldiers.get(userId);
        if (userSoldiers == null) {
            userSoldiers = new HashMap<Integer, Integer>();
            soldiers.put(userId, userSoldiers);
        }
        Integer currentCount = userSoldiers.get(type);
        if (currentCount != null) {
            count += currentCount;
        }
        userSoldiers.put(type, count);
    }

    // 针对monster不在此方法计算伤损比例
    private void processSoldiersInBattle(long userId, Map<Integer, Integer> allSoldiers, Map<Integer, Integer> survivedSoldiers, BattleFieldMapNode mapNode, Map<Integer, Integer> woundedSoldiers,
            Map<Integer, Integer> deadSoldiers, double powerRate, Set<Long> attackers, BattlefieldNodeBattle battle) {

        // BattleCharacter battleChar = null;
        int loseIntRate = GlobalConf.instance.getAlliBattleLostRate();
        int woundIntRate = GlobalConf.instance.getAlliBattleWoundRate();
        double surviveRate = Math.max(0, (Math.pow(powerRate, 0.5) - 0.1) * 0.6);
        if (userId == UserInfo.NPC_USER) {
            loseIntRate = 1000;
            woundIntRate = 0;
            surviveRate = 0;
        }

        surviveRate = Math.max(surviveRate, 1 - loseIntRate / ConstantConfig.base_percent_value);
        double woundRate = woundIntRate / ConstantConfig.base_percent_value;
        woundRate = Math.min(1, woundRate);

        LoggerService.debug("user {} surviveRate {} woundRate {}  survivedSoldiers {} allSoldiers{} ", userId, surviveRate, woundRate, JsonUtils.toString(survivedSoldiers), JsonUtils
                .toString(allSoldiers));

        for (Entry<Integer, Integer> entry : allSoldiers.entrySet()) {
            int gid = entry.getKey();
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
            if (conf.isMonster()) {
                continue;
            }

            int totalCount = entry.getValue();
            int survivedCount = survivedSoldiers.containsKey(gid) ? survivedSoldiers.get(gid) : 0;
            if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
                survivedCount = 1;
            }
            if (survivedCount - totalCount > 0) { // 战斗计算时可能有1个兵的误差，原因还没找
                LoggerService.error("survivedCount - totalCount > 0 user {} gid {} total {} survived {} ", userId, gid, totalCount, survivedCount);
                survivedCount = totalCount;
                survivedSoldiers.put(gid, survivedCount);
            }
            int deadCount = totalCount - survivedCount;
            int surviveAdd = (int) (deadCount * surviveRate);
            survivedCount += surviveAdd;
            deadCount -= surviveAdd;
            int woundedCount = (int) (deadCount * (woundRate));
            deadCount -= woundedCount;
            if (deadCount < 0) {
                throw RPCExceptions.unknow(String.format("gid %d total %d survived %d dead %d lostAdd %d wounded %d ", gid, totalCount, survivedCount, deadCount, surviveAdd, woundedCount));
            }
            if (woundedCount > 0) {
                woundedSoldiers.put(gid, woundedCount);
            }

            if (deadCount > 0) {
                deadSoldiers.put(gid, deadCount);
            }
            if (survivedCount > 0) {
                survivedSoldiers.put(gid, survivedCount);
            }
        }

        if (userId != UserInfo.NPC_USER) {
            // 处理伤兵
            processWoundedSoldiers(userId, woundedSoldiers, deadSoldiers);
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
}
