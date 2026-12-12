package com.camelgames.alliancebattleserver.service.battle;

import com.camelgames.alliancebattleserver.GameStorageManager;
import com.camelgames.alliancebattleserver.bean.TroopInfo;
import com.camelgames.alliancebattleserver.service.AllianceTroopService;
import com.camelgames.alliancebattleserver.service.AllianceWarBattleService;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.alliancebattleserver.service.BattleUserService;
import com.camelgames.alliancebattleserver.service.CacheService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.alliancebattleserver.service.nodeoperator.NodeOperator;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNodeManager;
import com.camelgames.alliancebattleserver.world.NodeBattle;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.alliancebattleserver.world.WorldNodeBattleManager;
import com.camelgames.alliancebattleserver.world.WorldWarUser;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleReport;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleReportResult;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.cross.bean.CrossUserWar;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleWarriorData;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class AllianceWarBattleResultService {
    public static AllianceWarBattleResultService instance;

    GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public AlliBattleReport findById(long id) {
        return this.storageManager.get(AlliBattleReport.class, id);
    }

    public AllianceWarBattleResultService() {
        instance = this;
    }

    public BattleResult processBattle(NodeBattle battle) {
        BattleData battleData = battle.getFinalBattleData();
        AllianceWarMapNode mapNode = AllianceWarMapNodeManager.instance.getWriteNode(battle.getNodeId());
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
        long startTime = Time.nowLong();
        boolean isAttackerWin = battleData.attackerWin;//calcSurvivedSoldierMap(battle, mapNode, survivedSoldierMap);
        LoggerService.debug("processBattle-calcsurvive battle:{},useTime:{}", battle.getId(), Time.nowLong() - startTime);
        startTime = Time.nowLong();

        Map<Long, TroopInfo> warTroopMap = AllianceWarService.instance.getTroopMap(mapNode.getAllianceWarId());
        ArrayList<TroopInfo> allTroops = new ArrayList<TroopInfo>();
        Map<Long, TroopInfo> troops = Maps.newHashMap();
        for (BattleTroopData troopData : battleData.joinedTroopDataList) {
            long userId = troopData.userId;
            AllianceTroopService.instance.updateTroopStatus(userId, TroopStatus.stay);
            TroopInfo troopInfo = warTroopMap.get(userId);
            troopInfo.setTroopStatus(TroopStatus.stay);
            AllianceTroopService.instance.update(troopInfo);

            allTroops.add(troopInfo);
            troops.put(userId, troopInfo);

            if (!userIds.contains(userId)) {
                userIds.add(userId);
                if (NodeOperator.isEnemy(mapNode, userId)) {
                    attackers.add(userId);
                } else {
                    defenders.add(userId);
                }
            }
        }

        for (long userId : battleData.retreatedUserSoldiers.keySet()) {
            retreatUserIds.add(userId);
        }
        LoggerService.debug("processBattle-initTroops battle:{},useTime:{}", battle.getId(), Time.nowLong() - startTime);
        startTime = Time.nowLong();

        processTroopsInBattle(allTroops,fallSoldierMap, survivedSoldierMap, mapNode, woundedSoliderMap, deadSoldierMap, attackers, battle);
        LoggerService.debug("processBattle-processWounded battle:{},userTime:{}", battle.getId(), Time.nowLong() - startTime);
        startTime = Time.nowLong();

        killSoliderMap = processKilledSoldiersInBattle(battle, attackers, woundedSoliderMap);
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = processKilledSoldiersPopInBattle(battle, attackers, woundedSoliderMap);

        Map<Long, PvpUser> attackerMap = createPvpUserMap(attackers, survivedSoldierMap, woundedSoliderMap, killSoliderMap,killSoldierPopMap, troops);
        Map<Long, PvpUser> defenderMap = createPvpUserMap(defenders, survivedSoldierMap, woundedSoliderMap, killSoliderMap,killSoldierPopMap, troops);

        AlliBattleReport battleReport = createBattleReport(mapNode, battle);//
        LoggerService.debug("processBattle-create battle report battle:{}, useTime:{}", battle.getId(), (Time.nowLong() - startTime));
        startTime = Time.nowLong();

        long warId = mapNode.getAllianceWarId();
        List<Integer> serverIds = new ArrayList<Integer>();
        Map<Integer, List<Long>> serverUserMap = new HashMap<Integer, List<Long>>();
        List<Long> allUserList = new ArrayList<Long>();
        allUserList.addAll(attackers);
        allUserList.addAll(defenders);
        for (Long userId : allUserList) {
            WorldWarUser attUser = CacheService.instance.getUser(userId);
            if (attUser != null) {
                List<Long> userList = serverUserMap.get(attUser.getServerId());
                if (userList == null) {
                    userList = new ArrayList<Long>();
                    serverUserMap.put(attUser.getServerId(), userList);
                }
                if (!userList.contains(userId)) {
                    userList.add(userId);
                }
                if (!serverIds.contains(attUser.getServerId())) {
                    serverIds.add(attUser.getServerId());
                }
            }
        }

        AlliBattleReportResult attackResult = new AlliBattleReportResult();
        attackResult.setAttack(true);
        attackResult.setEndTime(battleReport.getEndTime());
        attackResult.setNodeId(mapNode.getNodeId());
        attackResult.setPlayBackId(battleReport.getId());
        attackResult.setServers(serverIds);
        attackResult.setUsers(serverUserMap);
        attackResult.setWin(isAttackerWin);
        attackResult.setAttackers(attackerMap);
        attackResult.setDefenders(defenderMap);
        attackResult.setQuickFight(battle.isQuickFight());
        createReportResult(attackResult);

        LoggerService.debug("processBattle-create reportResult battle:{},useTime:{}", battle.getId(), (Time.nowLong() - startTime));
        startTime = Time.nowLong();

        Map<Long, Map<Integer, Integer>> userKillSoldierCountMap = calcUserKillSoliderMap(killSoliderMap, deadSoldierMap, woundedSoliderMap, attackers, defenders);
        List<CrossUserWar> crossUserWarList = AllianceWarService.instance.getWarUserList(warId);
        Map<Long, CrossUserWar> crossUserWarMap = new HashMap<Long, CrossUserWar>();
        for (CrossUserWar userWar : crossUserWarList) {
            crossUserWarMap.put(userWar.getUserId(), userWar);
        }

        for (Long userId : userKillSoldierCountMap.keySet()) {
            CrossUserWar userWar = crossUserWarMap.get(userId);
            if (userWar == null) {
                userWar = AllianceWarService.instance.createCrossUserWar(userId, warId);
            }
            userWar.addKilledSoldier(userKillSoldierCountMap.get(userId));
            AllianceWarService.instance.updateCrossUserWar(userWar);

            WorldMessageManager.instance.getAlliBattleUpdateUser(userWar.getUserId()).killScore = AllianceWarService.instance.calcKillScore(userWar.getKilledLevelCount());
        }

        LoggerService.debug("processBattle-create cross user war battle:{},useTime:{}", battle.getId(), (Time.nowLong() - startTime));

        BattleResult result = new BattleResult(mapNode, battle, isAttackerWin, allTroops, userIds, attackers, defenders, null, null, battleReport, survivedSoldierMap, woundedSoliderMap,
                deadSoldierMap, killSoliderMap,killSoldierPopMap, retreatUserIds);
        result.setBattleResultId(attackResult.getId());
        result.setBattleResultServerUsers(serverUserMap);

        WorldNodeBattleManager.instance.submitDeleteBattle(battle);
        LoggerService.logBattle(result);
        for (long userId : userIds) {
            AllianceWarService.instance.logBattleLog(userId, warId, woundedSoliderMap, killSoliderMap);
        }
        return result;
    }

    private void createReportResult(AlliBattleReportResult reportResult) {
        storageManager.create(reportResult);
    }

    public AlliBattleReportResult getAlliBattleReportResult(long id) {
        return this.storageManager.get(AlliBattleReportResult.class, id);
    }

    private Map<Long, PvpUser> createPvpUserMap(Set<Long> users, Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoliderMap , Map<Long, Map<Integer, Integer>> killSoldierPopMap, Map<Long, TroopInfo> troops) {
        Map<Long, PvpUser> map = Maps.newHashMap();
        for (long userId : users) {
            WorldWarUser wu = CacheService.instance.getUser(userId);
            if (wu != null) {
                PvpUser pu = new PvpUser();
                pu.setUserId(userId);
                Map<Integer, Integer> survivied = Maps.newHashMap();
                if (survivedSoldierMap.containsKey(userId))
                    survivied = survivedSoldierMap.get(userId);
                pu.setSurvivals(survivied);

                Map<Integer, Integer> wounded = Maps.newHashMap();
                if (woundedSoliderMap.containsKey(userId))
                    wounded = woundedSoliderMap.get(userId);
                pu.setWounded(wounded);

                Map<Integer, Integer> kill = Maps.newHashMap();
                if (killSoliderMap.containsKey(userId))
                    kill = killSoliderMap.get(userId);
                pu.setKills(kill);
                if(killSoldierPopMap.containsKey(userId)){
                    pu.addKillPop(killSoldierPopMap.get(userId));
                }
//                if (soldiersConstainsPet(survivied)) {
//                    pu.setPetName(wu.getPetName());
//                }
                Map<Integer, Integer> battleTech = GameUtility.convertIntListToMap(wu.getTechs());
                List<Integer> fighterTech = wu.getFighterTech(troops.get(userId).getFighterNumber());
                pu.setTechs(GameUtility.convertMapToIntList(GameUtility.add(battleTech, GameUtility.convertIntListToMap(fighterTech))));
                pu.setTitanBattleInfo(wu.getTitanBattleInfo());
                pu.setTitanSkinInfo(wu.getTitanSkinBattleInfo());
                pu.setFightBattleInfo(wu.getFighterBattleInfo(troops.get(userId).getFighterNumber()));
                pu.setAllianceId(wu.getAllianceId());
//                pu.setMagics(wu.getMagics());
                map.put(userId, pu);
            }
        }
        return map;
    }

    public Map<Long, Map<Integer, Integer>> calcUserKillSoliderMap(Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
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
                Map<Integer, Integer> allOppDeathSoldierMap = null;
                if (attackers.contains(userId)) {
                    int userkillCount = userKillTotalCountMap.get(userId);
                    tvalue = attackerKillTotalCount == 0 ? 0 : new BigDecimal((double) userkillCount).divide(new BigDecimal((double) attackerKillTotalCount), 6, BigDecimal.ROUND_HALF_DOWN)
                            .doubleValue();
                    // 根据比例算出所有对方被杀等级的数量
                    allOppDeathSoldierMap = defencerDeadSoldierMap;
                } else {
                    int userkillCount = userKillTotalCountMap.get(userId);
                    tvalue = defencerTotalKillCount == 0 ? 0 : new BigDecimal((double) userkillCount).divide(new BigDecimal((double) defencerTotalKillCount), 6, BigDecimal.ROUND_HALF_DOWN)
                            .doubleValue();
                    // 根据比例算出所有对方被杀等级的数量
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

    
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersInBattle(NodeBattle battle, Set<Long> attackers,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap) {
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
            attackerFinalTotalKill = totalKills[1];
            defenderFinalTotalKill = totalKills[0];
        }
        
        adjustKilledSoldierMap(killMap, attackers, attackerTotalKill, defenderTotalKill, attackerFinalTotalKill, defenderFinalTotalKill);
        return killMap;
    }
    
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersPopInBattle(NodeBattle battle, Set<Long> attackers,Map<Long, Map<Integer, Integer>> woundedSoliderMap) {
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
    

    private AlliBattleReport createBattleReport(AllianceWarMapNode mapNode, NodeBattle battle) {
        List<BattleTroopData> joinedTroopDataList = battle.getFinalBattleData().joinedTroopDataList;
        BattleTroopData defendTroop = null;
        for (BattleTroopData troopData : joinedTroopDataList) {
            if (!NodeOperator.isEnemy(mapNode, troopData.userId)) {
                defendTroop = troopData;
                break;
            }
        }
        if (defendTroop == null) {
            return null;
        }
        BattleData battleData = AllianceWarBattleService.instance.createInitBattleData(mapNode, battle);
        battleData.marchingTroops = joinedTroopDataList;
        battleData.retreatUsers = battle.retreatUsers;
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        battleData.alliBattleFirstAttackNodeId = 1;
        AlliBattleReport battleReport = new AlliBattleReport();
        battleReport.setNodeId(mapNode.getId());
        battleReport.setStartTime((int) (battle.getStartTime() / 1000));
        battleReport.setEndTime((int) (battle.getFinishTime() / 1000));
        battleReport.setNodeId(mapNode.getNodeId());
        battleReport.setWarId(mapNode.getAllianceWarId());
        battleData.setArmySourceId();
        
        if (GlobalConf.instance.getPvpDamageRate() != 0) {
            battleData.pvpDamageRate = GlobalConf.instance.getPvpDamageRate();
        }

        try {
            battleReport.setData(MyMessagePack.getInstance().write(battleData));
        } catch (IOException e) {
            throw RPCExceptions.unknow(e);
        }
        storageManager.create(battleReport);
        return battleReport;
    }

    public void processTroopsInBattle(List<TroopInfo> allTroops, Map<Long, Map<Integer, Integer>> fallSoldiers,Map<Long, Map<Integer, Integer>> allSurvivedSoldiers, AllianceWarMapNode mapNode, Map<Long, Map<Integer, Integer>> allWoundedSolider,
            Map<Long, Map<Integer, Integer>> allDeadSolider, Set<Long> attackers, NodeBattle battle) {
        Map<Long, Map<Integer, Integer>> allUserSoldiers = new LinkedHashMap<Long, Map<Integer, Integer>>();
        int attackerPower = 0;
        int defenderPower = 0;
        for (TroopInfo troopInfo : allTroops) {
            Map<Integer, Integer> soldiers = allUserSoldiers.get(troopInfo.getUserId());
            Map<Integer, Integer> soldiers2 = troopInfo.getSoldiers();
            soldiers = GameUtility.add(soldiers, soldiers2);
            allUserSoldiers.put(troopInfo.getUserId(), soldiers);
            troopInfo.setSoldiers(null);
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
        }
        allSurvivedSoldiers = new HashMap<Long, Map<Integer, Integer>>(allSurvivedSoldiers);
        for (TroopInfo troopInfo : allTroops) {
            troopInfo.setSoldiers(allSurvivedSoldiers.remove(troopInfo.getUserId()));
            AllianceTroopService.instance.update(troopInfo);
        }
    }

    public boolean calcSurvivedSoldierMap(NodeBattle battle, AllianceWarMapNode mapNode, Map<Long, Map<Integer, Integer>> survivedSoldierMap) {
        BattleData battleData = battle.getFinalBattleData();
        boolean isAttackWin = false;
        for (BattleArmyData armyData : battleData.snapData.armies) {
            for (BattleWarriorData warriorData : armyData.warriors) {
                for (Entry<Long, Map<Integer, Double>> entry : warriorData.soldiers.entrySet()) {
                    long userId = entry.getKey();
                    boolean isEnemy = NodeOperator.isEnemy(mapNode, userId);
                    for (Entry<Integer, Double> entry2 : entry.getValue().entrySet()) {
                        int gid = entry2.getKey();
                        int count = (int) Math.ceil(entry2.getValue());
                        addSoldier(survivedSoldierMap, userId, gid, count);
                        if (isEnemy && count > 0) {
                            isAttackWin = true;
                        }
                    }
                }
            }
        }
        for (BattleTroopData troopData : battleData.enteringTroops) {
            long userId = troopData.userId;
            boolean isEnemy = NodeOperator.isEnemy(mapNode, userId);
            for (BattleTroopWarriorData warriorData : troopData.warriors) {
                for (Entry<Integer, Double> entry : warriorData.soldiers.entrySet()) {
                    int gid = entry.getKey();
                    int count = entry.getValue().intValue();
                    addSoldier(survivedSoldierMap, userId, gid, count);
                    if (isEnemy && count > 0) {
                        isAttackWin = true;
                    }
                }
            }
        }
        for (long userId : battleData.retreatedUserSoldiers.keySet()) {
            Map<Integer, Integer> soldiers = battleData.retreatedUserSoldiers.get(userId);
            for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
                addSoldier(survivedSoldierMap, userId, entry.getKey(), entry.getValue());
            }
        }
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

    public void processSoldiersInBattle(long userId, Map<Integer, Integer> allSoldiers, Map<Integer, Integer> survivedSoldiers, AllianceWarMapNode mapNode, Map<Integer, Integer> woundedSoldiers,
            Map<Integer, Integer> deadSoldiers, double powerRate, Set<Long> attackers, NodeBattle battle) {
        // BattleCharacter battleChar = null;
        int loseIntRate = GlobalConf.instance.getAlliBattleLostRate();
        int woundIntRate = GlobalConf.instance.getAlliBattleWoundRate();

        double surviveRate = Math.max(0, (Math.pow(powerRate, 0.5) - 0.1) * 0.6);
        surviveRate = Math.max(surviveRate, 1 - loseIntRate / ConstantConfig.base_percent_value);
        double woundRate = woundIntRate / ConstantConfig.base_percent_value;
        woundRate = Math.min(1, woundRate);

        for (Entry<Integer, Integer> entry : allSoldiers.entrySet()) {
            int gid = entry.getKey();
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
        LoggerService.debug("user {} surviveRate {} woundRate {}  survivedSoldiers {} allSoldiers{} ", userId, surviveRate, woundRate, JsonUtils.toString(survivedSoldiers), JsonUtils
                .toString(allSoldiers));
        processWoundedSoldiers(userId, woundedSoldiers, deadSoldiers);

    }

    private void processWoundedSoldiers(long userId, Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deatSoldiers) {
        CrossUserArmy army = BattleUserService.instance.getUserArmy(userId);
        army.addWoundedSoldier(woundedSoldiers);
        BattleUserService.instance.updateUserArmy(army);
    }

//    private boolean soldiersConstainsPet(Map<Integer, Integer> soldiers) {
//        for (Integer gid : soldiers.keySet()) {
//            if (GlobalType.isPet(gid)) {
//                return true;
//            }
//        }
//        return false;
//    }
    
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
