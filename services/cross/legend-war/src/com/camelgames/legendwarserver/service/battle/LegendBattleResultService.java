package com.camelgames.legendwarserver.service.battle;

import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameEnums.BattleCharacter;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.BattleSceneConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.LegendWarKillConfManager;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleWarriorData;
import com.camelgames.doomsdayserver.service.KillScoreManager;
import com.camelgames.doomsdayserver.service.battle.NpcBattleResult;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.service.LegendArmyService;
import com.camelgames.legendwarserver.service.LegendCityNodeService;
import com.camelgames.legendwarserver.service.LegendMailService;
import com.camelgames.legendwarserver.service.LegendOfflineMsgService;
import com.camelgames.legendwarserver.service.LegendOptimizeManager;
import com.camelgames.legendwarserver.service.LegendRewardService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.service.LegendWarFlagService;
import com.camelgames.legendwarserver.service.LoggerService;
import com.camelgames.legendwarserver.world.LegendBattle;
import com.camelgames.legendwarserver.world.LegendCityNode;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendAlliance;
import com.camelgames.legendwarserver.world.WorldLegendAllianceManager;
import com.camelgames.legendwarserver.world.WorldLegendBattleManager;
import com.camelgames.legendwarserver.world.WorldLegendMapManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class LegendBattleResultService {
    MyMessagePack msgpack = new MyMessagePack();
    GameStorageManager storageManager;
    public static LegendBattleResultService instance;

    public LegendBattleResultService() {
        instance = this;
    }

    public LegendBattleResult processBattle(LegendBattle battle) {
        battle = WorldLegendBattleManager.getInstance(battle.getWarId()).getBattleWrite(battle.getId());
        BattleData battleData = battle.getFinalBattleData();
        LegendMapNode mapNode = LegendMapNodeManager.getInstance(battle.getWarId()).getMapNodeWrite(battle.getNodeId());
        mapNode.setInBattle(false);
        mapNode.needSync();
        mapNode.update();

        List<Long> userIds = new ArrayList<Long>();
        Set<Long> retreatUserIds = Sets.newHashSet();
        Set<Long> attackers = Sets.newHashSet();
        Set<Long> defenders = Sets.newHashSet();
        List<Long> allianceIds = new ArrayList<Long>();
        // 剩余兵处理
        Map<Long, Map<Integer, Integer>> fallSoldierMap = computeFallSoldierMap(battleData.scores);
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> deathSoliderMap = Maps.newHashMap();
        boolean isAttackerWin = battleData.attackerWin;
//        for (BattleArmyData armyData : battleData.snapData.armies) {
//            for (BattleWarriorData warriorData : armyData.warriors) {
//                for (Entry<Long, Map<Integer, Double>> entry : warriorData.soldiers.entrySet()) {
//                    long userId = entry.getKey();
//                    boolean isEnemy = LegendBattleService.instance.isEnemy(userId, mapNode);
//                    for (Entry<Integer, Double> entry2 : entry.getValue().entrySet()) {
//                        int gid = entry2.getKey();
//                        int count = (int) Math.ceil(entry2.getValue());
//                        addSoldier(survivedSoldierMap, userId, gid, count);
////                        if (isEnemy) {
////                            isAttackerWin = true;
////                        }
//                    }
//                }
//            }
//        }
//        for (BattleTroopData troopData : battleData.enteringTroops) {
//            long userId = troopData.userId;
//            boolean isEnemy = LegendBattleService.instance.isEnemy(userId, mapNode);
//            for (BattleTroopWarriorData warriorData : troopData.warriors) {
//                for (Entry<Integer, Double> entry : warriorData.soldiers.entrySet()) {
//                    int gid = entry.getKey();
//                    int count = entry.getValue().intValue();
//                    addSoldier(survivedSoldierMap, userId, gid, count);
////                    if (isEnemy) {
////                        isAttackerWin = true;
////                    }
//                }
//            }
//        }
//        for (long userId : battleData.retreatedUserSoldiers.keySet()) {
//            Map<Integer, Integer> soldiers = battleData.retreatedUserSoldiers.get(userId);
//            retreatUserIds.add(userId);
//            for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
//                addSoldier(survivedSoldierMap, userId, entry.getKey(), entry.getValue());
//            }
//        }
        
        retreatUserIds = new HashSet<Long>(battleData.retreatedUserSoldiers.keySet());

        Set<Long> petStaminaUserIds = Sets.newHashSet();
        ArrayList<LegendWarTroop> allTroops = new ArrayList<LegendWarTroop>();
        // 生成参与的troopinfo和userid集合
        for (LegendWarTroop troopInfo : LegendBattleService.instance.getBattleJoinedTroopList(battle.getFinalBattleData())) {
            long userId = troopInfo.getUserId();
            if (userId != UserInfo.NPC_USER) {
                LegendTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
                allTroops.add(troopInfo);
                LegendUserInfo userInfo = LegendService.instance.findLegendUser(userId);

                if (userInfo.hasAlliance() && allianceIds.contains(userInfo.getAllianceId())) {
                    allianceIds.add(userInfo.getAllianceId());
                }
                if (!userIds.contains(userId)) {
                    userIds.add(userId);
                    if (LegendBattleService.instance.isEnemy(userId, mapNode)) {
                        attackers.add(userId);
                    } else {
                        defenders.add(userId);
                    }
                }
            }
        }
        Set<Long> sosUserIds = Sets.newHashSet();
        
        Set<Long> heroWoundToSurvivedUserIds = Sets.newHashSet();
        Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap = Maps.newHashMap();//伤转活
        
        Map<Long, Integer> beforeBattlePowerMap = getUserTroopPowers(allTroops);
        processTroopsInBattle(allTroops, fallSoldierMap,survivedSoldierMap, mapNode, woundedSoliderMap, deathSoliderMap, attackers, battle, sosUserIds, heroWoundToSurvivedUserIds,heroWoundToSurvivedMap);
        Map<Long, Integer> powerLoseMap = processPowerLose(woundedSoliderMap, deathSoliderMap);
        
      

        BattleReport battleReport = createBattleReport(mapNode, battle);
//        Map<Long, Map<Integer, Integer>> killSoliderMap = processKilledSoldiersInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
        
        Map<Long, Map<Integer, Integer>> killSoliderMap = processKilledSoldiersInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = processKilledSoldiersPopInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap,
                deathSoliderMap);


        boolean kwfirst = false;
        boolean kwsecond = false;
        LegendBattleResult result = new LegendBattleResult(mapNode, battle, isAttackerWin, allTroops, userIds, attackers, defenders, powerLoseMap, beforeBattlePowerMap, battleReport,
                survivedSoldierMap, woundedSoliderMap, deathSoliderMap, killSoliderMap,killSoldierPopMap, retreatUserIds, sosUserIds, petStaminaUserIds, kwfirst, kwsecond, heroWoundToSurvivedMap);
        battle.delete();
        if (!mapNode.isNpc()) {
            // TODO LoggerService.logBattle(result);
        }
        return result;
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

    public Map<Long, Integer> getUserTroopPowers(List<LegendWarTroop> troops) {
        Map<Long, Integer> powers = Maps.newHashMap();
        for (LegendWarTroop troop : troops) {
            Integer power = powers.get(troop.getUserId());
            if (power == null) {
                power = 0;
            }
            power += WarriorConfManager.getInstance().getWarriorPower(troop.getSoldiers());
            powers.put(troop.getUserId(), power);
        }
        return powers;
    }

    public void sendQuickFightResult(long troopId, LegendMapNode mapNode, boolean isAttackerWin) {
        Set<Long> watcherIds = Sets.newHashSet(WorldLegendMapManager.instance.findWatchersWithNode(mapNode));
        LegendOptimizeManager.sendSendQuickFightBattleResult(watcherIds, troopId, isAttackerWin);
    }

    public void processPvpResult(LegendBattleResult battleResult) {
        LegendMapNode mapNode = battleResult.mapNode;
        LegendBattle battle = battleResult.battle;
        boolean isAttackerWin = battleResult.isAttackerWin;
        ArrayList<LegendWarTroop> troops = battleResult.troops;
        List<Long> userIds = battleResult.userIds;
        Set<Long> attackers = battleResult.attackers;
        Set<Long> defenders = battleResult.defenders;
        Map<Long, Integer> powerBeforeBattleMap = battleResult.powerBeforeBattleMap;
        Map<Long, Integer> powerLoseMap = battleResult.powerLoseMap;
        BattleReport battleReport = battleResult.battleReport;
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = battleResult.survivedSoldierMap;
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = battleResult.woundedSoliderMap;
        Map<Long, Map<Integer, Integer>> deathSoliderMap = battleResult.deathSoliderMap;
        Map<Long, Map<Integer, Integer>> killSoliderMap = battleResult.killSoliderMap;
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = battleResult.killSoldierPopMap;
        if (attackers.size() == 0)
            throw RPCExceptions.unknow();
        Map<Long, List<Integer>> robResMap = Maps.newHashMap();

        Map<Long, Map<Integer, Integer>> attackerSurvivedSoldiers = new HashMap<Long, Map<Integer, Integer>>();
        for (Long userId : survivedSoldierMap.keySet()) {
            if (attackers.contains(userId)) {
                attackerSurvivedSoldiers.put(userId, survivedSoldierMap.get(userId));
            }
        }

        Map<Long, Integer> increasePetXpMap = Maps.newHashMap();
        for (LegendWarTroop troop : troops) {
            if (robResMap.containsKey(troop.getUserId()) && attackers.contains(troop.getUserId())) {
                troop.setResources(GameUtility.convertIntListToMap(robResMap.get(troop.getUserId())));
            }
        }
        BurningBuild burningBuild = null;
        if (isAttackerWin) {
            int attackTotalPower = 0;
            for (long userId : userIds) {
                if (attackers.contains(userId) && powerBeforeBattleMap.containsKey(userId)) {
                    attackTotalPower += powerBeforeBattleMap.get(userId);
                }
            }
            burningBuild = damageMapNode(attackerSurvivedSoldiers, mapNode, battleReport, attackTotalPower);
        }

        LegendOptimizeManager.sendGetBattleResultMessage(battle, battleResult);

        Map<Long, Integer> v1 = this.calcKillScore(userIds, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders); // 战斗积分,杀敌
        Map<Long, Integer> v2 = Maps.newHashMap(); // 终结连胜加成
        Map<Long, Integer> v3 = Maps.newHashMap(); // 连续胜利次数
        Map<Long, Integer> v4 = Maps.newHashMap(); // 连胜加成 积分
        Map<Long, Integer> v5 = Maps.newHashMap(); // 连胜记录被终结
        Map<Long, Boolean> v6 = Maps.newHashMap(); // 当前连胜周期内，重复进攻某一玩家，战报内增加提示
                                                   // "当前连胜周期内，重复进攻将不会累计连胜次数"
        processWinScore(mapNode, isAttackerWin, attackers, defenders, v1, v2, v3, v4, v5, v6);
        recordKillScore(userIds, v1, v2, v4);

        createPvpMail(mapNode, burningBuild, battle.isQuickFight(), isAttackerWin, userIds, attackers, defenders, powerLoseMap, battleReport, survivedSoldierMap, woundedSoliderMap, deathSoliderMap,
                killSoliderMap,killSoldierPopMap, robResMap, battleResult, increasePetXpMap, v1, v2, v3, v4, v5, v6);

        for (long defenderId : defenders) {
            LegendOfflineMsgService.instance.pushOffline(defenderId, NoticeType.AttackEnd, 0);
        }

        for (long userId : userIds) {
            if (userId == UserInfo.NPC_USER || userId == UserInfo.NO_USER)
                continue;
            WorldLegendUserManager.getInstance().refreshUser(userId);
            LegendWarFlagService.instance.logBattleLog(userId, mapNode, woundedSoliderMap, killSoliderMap);
        }
        if (isAttackerWin) {
            LegendWarFlagService.instance.sendTicker(attackers);
        }
    }

    private float sum(int i) {
        float a = i;
        return a * (a + 1) / 2;
    }

    private void processWinScore(LegendMapNode mapNode, boolean isAttackerWin, Set<Long> attackers, Set<Long> defenders, Map<Long, Integer> v1, Map<Long, Integer> v2, Map<Long, Integer> v3,
            Map<Long, Integer> v4, Map<Long, Integer> v5, Map<Long, Boolean> v6) {
        if (mapNode.isCity()) {
            long defCityUser = mapNode.getUserId();
            int defWinNum = LegendWarFlagService.instance.getWinNum(defCityUser);
            for (long userId : attackers) {
                if (isAttackerWin) {
                    int baseKillScore = v1.containsKey(userId) ? v1.get(userId) : 0;

                    boolean continueWinCounted = LegendWarFlagService.instance.recordWinWar(userId, defCityUser);
                    v6.put(userId, continueWinCounted);
                    int winNum = LegendWarFlagService.instance.getWinNum(userId);

                    float loseRatio = defWinNum * GlobalConf.instance.getLegendWarWinRatio() * GlobalConf.instance.getLegendWarLoseRatio();
                    loseRatio = Math.min(1.5f, loseRatio);
                    int loseAddScore = (int) (loseRatio * baseKillScore);

                    float winRatio = winNum * GlobalConf.instance.getLegendWarWinRatio();
                    winRatio = Math.min(1.0f, winRatio);
                    int winAddScore = (int) (winRatio * baseKillScore);

                    v2.put(userId, loseAddScore);
                    v3.put(userId, winNum);
                    v4.put(userId, winAddScore);
                } else {
                    v5.put(userId, LegendWarFlagService.instance.getWinNum(userId));
                    LegendWarFlagService.instance.recordLoseWar(userId);
                }
            }

            if (isAttackerWin) {
                v5.put(defCityUser, LegendWarFlagService.instance.getWinNum(defCityUser));
                LegendWarFlagService.instance.recordLoseWar(defCityUser);
            }
        }
    }

    private Map<Long, Integer> processPowerLose(Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap) {
        Map<Long, Integer> powerLoseMap = Maps.newHashMap();
        for (Long userId : woundedSoliderMap.keySet()) {
            int power = WarriorConfManager.getInstance().getWarriorPower(woundedSoliderMap.get(userId));
            if (powerLoseMap.containsKey(userId)) {
                power += powerLoseMap.get(userId);
            }
            powerLoseMap.put(userId, power);
        }
        for (Long userId : deathSoliderMap.keySet()) {
            int power = WarriorConfManager.getInstance().getWarriorPower(deathSoliderMap.get(userId));
            if (powerLoseMap.containsKey(userId)) {
                power += powerLoseMap.get(userId);
            }
            powerLoseMap.put(userId, power);
        }
        return powerLoseMap;
    }

    private void createPvpMail(LegendMapNode mapNode, BurningBuild burningBuild, boolean isQuickFight, boolean isAtkWin, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            Map<Long, Integer> powerLoseMap, BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap, 
            Map<Long, Map<Integer, Integer>> killSoldierPopMap,Map<Long, List<Integer>> robResMap, LegendBattleResult battleResult,
            Map<Long, Integer> increasePetXpMap, Map<Long, Integer> v1Map, Map<Long, Integer> v2Map, Map<Long, Integer> v3Map, Map<Long, Integer> v4Map, Map<Long, Integer> v5Map,
            Map<Long, Boolean> v6Map) {
        Map<Long, PvpUser> attackerMap = Maps.newHashMap();
        Map<Long, PvpUser> defenderMap = Maps.newHashMap();
        for (long userId : userIds) {
            WorldLegendUser uInfo = WorldLegendUserManager.getInstance().getUserRead(userId);
            if (uInfo == null)
                continue;
            PvpUser pvpUser = new PvpUser();
            pvpUser.setUserId(userId);
            pvpUser.setPowerLose(powerLoseMap.get(userId));
            // 设置资源量
            if (robResMap != null && robResMap.containsKey(userId)) {
                pvpUser.setResource(robResMap.get(userId));
            }

            // 设置战斗数据详细信息
            pvpUser.addSurvived(survivedSoliderMap.get(userId));
            pvpUser.addWounded(woundedSoliderMap.get(userId));
            pvpUser.addDeath(deathSoliderMap.get(userId));
            pvpUser.addKill(killSoliderMap.get(userId));
            pvpUser.addKillPop(killSoldierPopMap.get(userId));
            pvpUser.setTechs(LegendBattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
            pvpUser.setTitanBattleInfo(LegendBattleService.instance.getTitanBattleInfoFromBattleResult(battleResult, userId));
            pvpUser.setTitanSkinInfo(LegendBattleService.instance.getTitanSkinInfoFromBattleResult(battleResult, userId));
            pvpUser.setFightBattleInfo(LegendBattleService.instance.getFighterBattleInfoFromBattleResult(battleResult, userId));
            pvpUser.setNodeId(uInfo.getCityNodeId());
            pvpUser.setNodex(LegendMapNode.idToX(uInfo.getCityNodeId()));
            pvpUser.setNodey(LegendMapNode.idToY(uInfo.getCityNodeId()));
            pvpUser.setServerId(uInfo.getServerId());
            if (attackers.contains(userId))
                attackerMap.put(pvpUser.getUserId(), pvpUser);
            else
                defenderMap.put(pvpUser.getUserId(), pvpUser);

            pvpUser.setAllianceId(uInfo.getAllianceId());

            pvpUser.setFullData(1);
            pvpUser.setUserName(uInfo.getName());
            pvpUser.setUserSysIcon(uInfo.getSystemIcon());
            pvpUser.setUserCusIcon(uInfo.getCustomIcon());
            pvpUser.setIconBox(uInfo.getIconBox());
            if (uInfo.hasAlliance()) {
                WorldLegendAlliance worldAlliance = WorldLegendAllianceManager.getInstance().getAllianceRead(uInfo.getAllianceId());
                if (worldAlliance != null) {
                    pvpUser.setAllianceFullName(worldAlliance.getName());
                    pvpUser.setAllianceShortName(worldAlliance.getShortName());
                    pvpUser.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
                }
            }
            if (v1Map.containsKey(userId)) {
                pvpUser.setLegendV1(v1Map.get(userId));
            }
            if (v2Map.containsKey(userId)) {
                pvpUser.setLegendV2(v2Map.get(userId));
            }
            if (v3Map.containsKey(userId)) {
                pvpUser.setLegendV3(v3Map.get(userId));
            }
            if (v4Map.containsKey(userId)) {
                pvpUser.setLegendV4(v4Map.get(userId));
            }
            if (v5Map.containsKey(userId)) {
                pvpUser.setLegendV5(v5Map.get(userId));
            }
            pvpUser.setStatues(uInfo.getStatues());
        }

        Map<Integer, Integer> totalRobRes = Maps.newHashMap();
        for (long userId : attackers) {
            if (robResMap != null && robResMap.containsKey(userId)) {
                Map<Integer, Integer> robMap = GameUtility.convertIntListToMap(robResMap.get(userId));
                totalRobRes = GameUtility.add(totalRobRes, robMap);
            }
        }

        LegendMailService.instance.sendPvpMail(userIds, mapNode, burningBuild, isQuickFight, isAtkWin, battleReport, attackerMap, defenderMap, totalRobRes, false, increasePetXpMap, v6Map,battleResult.heroWoundToSurvivedMap);
    }

    public void processTroopsInBattle(List<LegendWarTroop> allTroops,Map<Long, Map<Integer, Integer>> fallSoldiers, Map<Long, Map<Integer, Integer>> allSurvivedSoldiers, LegendMapNode mapNode, Map<Long, Map<Integer, Integer>> allWoundedSolider,
            Map<Long, Map<Integer, Integer>> allDeadSolider, Set<Long> attackers, LegendBattle battle, Set<Long> sosUserIds, Set<Long> heroWoundToSurvivedUserIds,Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        Map<Long, Map<Integer, Integer>> allUserSoldiers = new LinkedHashMap<Long, Map<Integer, Integer>>();
        int attackerPower = 0;
        int defenderPower = 0;
        for (LegendWarTroop troopInfo : allTroops) {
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
        
        Map<Long,Double> heroWoundToSurvivedRateMap = Maps.newHashMap();
        for(long userId : allUserSoldiers.keySet()){
            computeHeroWoundToSurvivedRateMap(userId, heroWoundToSurvivedRateMap, heroWoundToSurvivedUserIds, mapNode);
        }
        
        double powerRate = defenderPower > attackerPower ? attackerPower * 1.0 / defenderPower : defenderPower * 1.0 / attackerPower;
        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            LegendUserInfo userInfo = LegendService.instance.findLegendUser(entry.getKey());
            Map<Integer, Integer> userSoldiers = entry.getValue();
            Map<Integer, Integer> survivedSoldiers = allSurvivedSoldiers.get(entry.getKey());
            if (survivedSoldiers == null) {
                survivedSoldiers = Maps.newHashMap();
                allSurvivedSoldiers.put(entry.getKey(), survivedSoldiers);
            }

            Map<Integer, Integer> deadSoldiers = allDeadSolider.get(entry.getKey());
            if (deadSoldiers == null) {
                deadSoldiers = Maps.newHashMap();
                allDeadSolider.put(entry.getKey(), deadSoldiers);
            }

            Map<Integer, Integer> woundedSoldiers = allWoundedSolider.get(entry.getKey());
            if (woundedSoldiers == null) {
                woundedSoldiers = Maps.newHashMap();
                allWoundedSolider.put(entry.getKey(), woundedSoldiers);
            }
            processSoldiersInBattle(userInfo, userSoldiers, survivedSoldiers, mapNode, woundedSoldiers, deadSoldiers, powerRate, attackers, battle, sosUserIds,heroWoundToSurvivedRateMap,heroWoundToSurvivedMap);
        }
        allSurvivedSoldiers = Maps.newHashMap(allSurvivedSoldiers);
        for (LegendWarTroop troopInfo : allTroops) {
            troopInfo.setSoldiers(allSurvivedSoldiers.remove(troopInfo.getUserId()));
            LegendTroopService.instance.update(troopInfo);
        }
    }
    
    /**
     * 英雄技能 伤兵转活兵
     * @param attackUserId
     * @param heroWoundToSurvivedRateMap
     * @param heroWoundToSurvivedUserIds
     * @param mapNode
     */
    private void computeHeroWoundToSurvivedRateMap(long attackUserId, Map<Long, Double> heroWoundToSurvivedRateMap, Set<Long> heroWoundToSurvivedUserIds, LegendMapNode mapNode) {
        double addWoundedRate = (LegendService.instance.getUserEffectValue(attackUserId, TechEffectType.recoverWound) / ConstantConfig.base_percent_value);
        if (addWoundedRate > 0) {
            heroWoundToSurvivedRateMap.put(attackUserId, addWoundedRate);
            LoggerService.debug("user {} skillatk heroSso attack mapNode {} success, woundRate {}", attackUserId, mapNode.getId(), addWoundedRate);
            heroWoundToSurvivedUserIds.add(attackUserId);
        }
    }

    public void processSoldiersInBattle(LegendUserInfo userInfo, Map<Integer, Integer> allSoldiers, Map<Integer, Integer> survivedSoldiers, LegendMapNode mapNode,
            Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deadSoldiers, double powerRate, Set<Long> attackers, LegendBattle battle, Set<Long> sosUserIds,
            Map<Long, Double> heroWoundToSurvivedRateMap,Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        BattleCharacter battleChar = null;
        if (LegendBattleService.instance.isEnemy(userInfo, mapNode) || mapNode.isNpc()) {
            battleChar = BattleCharacter.attack;
        } else if ((userInfo.getId() == mapNode.getUserId() && mapNode.isCity()) || mapNode.isResourceNode()) {
            battleChar = BattleCharacter.defence;
        } else {
            battleChar = BattleCharacter.help_defence;
        }
        MapBuildingConf buildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(mapNode.getTypeId(), 0);
        if (buildingConf == null) {
            throw RPCExceptions.unknow();
        }

        String battleSceneKey = buildingConf.getGid() + "_" + battleChar.id() + "_0";
        BattleSceneConf battleSceneConf = ConfigManager.getInstance().getBattleSceneConfMap().get(battleSceneKey);
        if (battleSceneConf == null) {
            battleSceneConf = BattleSceneConf.getDefaultConf();
        }
        double surviveRate = Math.max(0, (Math.pow(powerRate, 0.5) - 0.1) * 0.6);
        surviveRate = Math.max(surviveRate, 1 - battleSceneConf.getLostRate() / ConstantConfig.base_percent_value);
        double woundRate = 1;
        LoggerService.debug("user {} surviveRate {} woundRate {} survivedSoldiers {} allSoldiers{} ", userInfo.getId(), surviveRate, woundRate, JsonUtils.toString(survivedSoldiers), JsonUtils
                .toString(allSoldiers));
        
        //英雄技能的伤兵直接转活兵
        double heroWoundToSurvivedRate = 0;
        if(heroWoundToSurvivedRateMap.containsKey(userInfo.getId())){
            heroWoundToSurvivedRate = heroWoundToSurvivedRateMap.get(userInfo.getId());
        }
        
        for (Entry<Integer, Integer> entry : allSoldiers.entrySet()) {
            int gid = entry.getKey();
            int totalCount = entry.getValue();
            int survivedCount = survivedSoldiers.containsKey(gid) ? survivedSoldiers.get(gid) : 0;
            if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
                survivedCount = 1;
            }
            if (survivedCount - totalCount > 0) { // 战斗计算时可能有1个兵的误差，原因还没找
                LoggerService.error("survivedCount - totalCount > 0 user {} gid {} total {} survived {} ", userInfo.getId(), gid, totalCount, survivedCount);
                survivedCount = totalCount;
                survivedSoldiers.put(gid, survivedCount);
            }
            int deadCount = totalCount - survivedCount;

            int surviveAdd = (int) (deadCount * surviveRate);
            // if (gid == GlobalType.warriorPupplet.id()) { // 傀儡直接复活一部分
            // surviveAdd = (int) (deadCount * 0.7);
            // }
            survivedCount += surviveAdd;
            deadCount -= surviveAdd;
            int woundedCount = (int) (deadCount * (woundRate));
            deadCount -= woundedCount;
            if (deadCount < 0) {
                throw RPCExceptions.unknow(String.format("gid %d total %d survived %d dead %d lostAdd %d wounded %d ", gid, totalCount, survivedCount, deadCount, surviveAdd, woundedCount));
            }
            
            
            if(heroWoundToSurvivedRate > 0){
                int woundToSurvivedCount =  Math.min((int) (woundedCount * heroWoundToSurvivedRate), woundedCount);
                woundedCount -= woundToSurvivedCount;
                survivedCount += woundToSurvivedCount;
                
                Map<Integer, Integer> woundToSurvivedMap = heroWoundToSurvivedMap.get(userInfo.getId());
                if(woundToSurvivedMap == null){
                    woundToSurvivedMap = Maps.newHashMap();
                }
                woundToSurvivedMap.put(gid, woundToSurvivedCount);
                
                heroWoundToSurvivedMap.put(userInfo.getId(), woundToSurvivedMap);
                LoggerService.debug("user {} woundedCount {} heroWoundToSurvived gid {} count {} heroWoundToSurvivedRate {}",userInfo.getId(),woundedCount,gid,woundToSurvivedCount ,heroWoundToSurvivedRate);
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
        LoggerService.logSoldiers(userInfo.getId(), deadSoldiers, "dead_soldiers");
        processWoundedSoldiers(userInfo, woundedSoldiers, deadSoldiers);
    }

    public void processWoundedSoldiers(LegendUserInfo userInfo, Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deadSoldiers) {
        int hospitalCapacity = Integer.MAX_VALUE;
        List<Integer> allGid = new ArrayList<Integer>(WarriorConfManager.getInstance().getWarriorConfMap().keySet());
//        allGid.remove((Integer) GlobalType.warriorPupplet.id());
//        allGid.add(0, (Integer) GlobalType.warriorPupplet.id());
        Map<Integer, Integer> woundedToDead = new HashMap<Integer, Integer>();
        List<Integer> processedGid = new ArrayList<Integer>();
        for (int level = 99; level >= 0; level--) {
            List<Integer> currentGids = new ArrayList<Integer>();
            for (Integer gid : allGid) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
//                if(conf == null){
//                    LoggerService.error("processWoundedSoldiers Error conf not exsit Gid : {}",gid);
//                }
                if (!processedGid.contains(gid) && (conf.getLevel() == level || gid == GlobalType.warriorPupplet.id()) && woundedSoldiers.containsKey(gid)) {
                    currentGids.add(gid);
                    processedGid.add(gid);
                }
            }
            if (!currentGids.isEmpty()) {
                int currentTotal = 0;
                for (Integer gid : currentGids) {
                    currentTotal += woundedSoldiers.get(gid);
                }
                double rate = Math.min(currentTotal, hospitalCapacity) * 1.0 / currentTotal;
                currentTotal = Math.min(currentTotal, hospitalCapacity);
                hospitalCapacity -= currentTotal;
                for (int i = 0; i < currentGids.size(); i++) {
                    int gid = currentGids.get(i);
                    int count = (int) (woundedSoldiers.get(gid) * rate);
                    if (i == currentGids.size() - 1) {
                        count = currentTotal;
                    }
                    currentTotal -= count;
                    int dead = woundedSoldiers.get(gid) - count;
                    if (dead > 0) {
                        if (deadSoldiers.containsKey(gid)) {
                            deadSoldiers.put(gid, deadSoldiers.get(gid) + dead);
                        } else {
                            deadSoldiers.put(gid, dead);
                        }
                        woundedToDead.put(gid, dead);
                    }
                    woundedSoldiers.put(gid, count);
                }
            }
        }
        LegendArmyService.instance.addWoundedSoldiers(userInfo, woundedSoldiers);
        // todo 如果woundedToDead.size>0, 需要发邮件
    }

    // 战斗引擎算出来的杀兵数和战斗结果算出来的杀兵数是不一致的，一个是真实的杀兵，一个是要算拆损存活的，所以用一个比值重算一遍
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersInBattle(LegendBattle battle, Set<Long> attackers, Map<Long, Map<Integer, Integer>> survivedSoldierMap,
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
    
 // 战斗引擎算出来的杀兵数和战斗结果算出来的杀兵数是不一致的，一个是真实的杀兵，一个是要算拆损存活的，所以用一个比值重算一遍
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersPopInBattle(LegendBattle battle, Set<Long> attackers,
            Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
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

    private BurningBuild damageMapNode(Map<Long, Map<Integer, Integer>> attackerSoldiers, LegendMapNode mapNode, BattleReport battleReport, long attackTotalPower) {
        BurningBuild burningBuild = null;
        if (mapNode.isCity()) {
            LegendCityNode cityNode = (LegendCityNode) mapNode;
            LegendUserInfo userInfo = LegendService.instance.findLegendUser(cityNode.getUserId());
            burningBuild = LegendCityNodeService.instance.damage(userInfo);
        }
        return burningBuild;
    }

    private BattleReport createBattleReport(LegendMapNode mapNode, LegendBattle battle) {
        List<BattleTroopData> joinedTroopDataList = battle.getFinalBattleData().joinedTroopDataList;
        BattleTroopData defendTroop = null;
        for (BattleTroopData troopData : joinedTroopDataList) {
            if (!LegendBattleService.instance.isEnemy(troopData.userId, mapNode)) {
                defendTroop = troopData;
                break;
            }
        }
        if (defendTroop == null) {
            return null;
        }
        BattleData battleData = LegendBattleService.instance.createInitBattleData(mapNode, battle);
        battleData.marchingTroops = joinedTroopDataList;
        battleData.retreatUsers = battle.getRetreatUsers();
        battleData.attacker = battle.getFirstAttackerId();
        battleData.attackerLastPathX = battle.getFirstAttackerPosX();
        battleData.attackerLastPathY = battle.getFirstAttackerPosY();
        battleData.defender = battle.getFirstDefenderId();
        battleData.setArmySourceId();
        BattleReport battleReport = new BattleReport();
        battleReport.setNodeId(mapNode.getId());
        battleReport.setStartTime((int) (battle.getStartTime() / 1000));
        battleReport.setEndTime((int) (battle.getFinishTime() / 1000));
        if (battleData.defender > 0 && GlobalConf.instance.getPvpDamageRate() != 0) {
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

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    private Map<Long, Integer> calcKillScore(List<Long> userIds, Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders) {
        Map<Long, Integer> map = Maps.newHashMap();
        for (long userId : userIds) {
            if (userId == UserInfo.NPC_USER || userId == UserInfo.NO_USER)
                continue;
            int killScore = 0;
            try {
                Map<Integer, Integer> allDeathSoldiers = Maps.newHashMap();
                float rate = KillScoreManager.calcLegendKillSoliderRate(userId, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, 1.0f, allDeathSoldiers, false);
                for (Entry<Integer, Integer> ent : allDeathSoldiers.entrySet()) {
                    WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                    if (conf != null) {
                        killScore += WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey()) * ent.getValue() * LegendWarKillConfManager.getKillSoliderScore(conf.getLevel());
                    }
                }
                killScore = (int) (killScore * rate);
            } catch (Exception e) {
                LoggerService.error("LegendBattleResultService.recordKillScore error.", e);
            }
            map.put(userId, killScore);
        }
        return map;
    }

    private void recordKillScore(List<Long> userIds, Map<Long, Integer> v1, Map<Long, Integer> v2, Map<Long, Integer> v4) {
        for (long userId : userIds) {
            if (userId == UserInfo.NPC_USER || userId == UserInfo.NO_USER)
                continue;
            int baseScore = v1.containsKey(userId) ? v1.get(userId) : 0;
            int loseAddScore = v2.containsKey(userId) ? v2.get(userId) : 0;
            int winAddScore = v4.containsKey(userId) ? v4.get(userId) : 0;
            if (baseScore + loseAddScore + winAddScore > 0) {
                LegendRewardService.instance.giveReward(userId, GlobalType.lwScore.id(), 0, baseScore + loseAddScore + winAddScore);
            }
        }
    }

    public NpcBattleResult processActivityNpcResult(LegendBattle battle, LegendBattleResult battleResult, NpcConf conf) {
        Map<Integer, Double> bossLeftHpMap = getNpcLeftHp(battle);
        Map<Long, Double> userDamageMap = getNpcBattleUserDamageMap(battle);
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(conf.getSoldierGid());
        Map<Long, Long> damageScoreMap = getScoreMap(userDamageMap, warriorConf);
        NpcBattleResult npcBattleResult = new NpcBattleResult();
        npcBattleResult.bossLeftHpRate = battle.getFinalBattleData().leftBossHpRate;
        LoggerService.debug("processActivityNpcResult leftBossHpRate : {}", battle.getFinalBattleData().leftBossHpRate);
        npcBattleResult.bossLeftHpMap = bossLeftHpMap;
        npcBattleResult.userDamageMap = userDamageMap;
        npcBattleResult.wrriorConf = warriorConf;
        npcBattleResult.damageScoreMap = damageScoreMap;
        npcBattleResult.conf = conf;
        return npcBattleResult;
    }

    protected Map<Integer, Double> getNpcLeftHp(LegendBattle battle) {
        Map<Integer, Double> retMap = new HashMap<Integer, Double>();
        BattleData battleData = battle.getFinalBattleData();
        for (BattleArmyData armyData : battleData.snapData.armies) {
            for (BattleWarriorData warriorData : armyData.warriors) {
                for (Entry<Long, Map<Integer, Double>> entry : warriorData.soldiers.entrySet()) {
                    long userId = entry.getKey();
                    if (userId == UserInfo.NPC_USER) {
                        for (Entry<Integer, Double> entry2 : entry.getValue().entrySet()) {
                            int gid = entry2.getKey();
                            double leftHp = entry2.getValue();
                            retMap.put(gid, leftHp);
                        }
                    }
                }
            }
        }
        return retMap;
    }

    private Map<Long, Double> getNpcBattleUserDamageMap(LegendBattle battle) {
        Map<Long, Double> killMap = new HashMap<Long, Double>();
        for (Entry<Long, Map<Integer, List<Double>>> entry : battle.getFinalBattleData().scores.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, List<Double>> scores = entry.getValue();
            double totalScore = 0;
            for (Entry<Integer, List<Double>> scoreItem : scores.entrySet()) {
                totalScore += scoreItem.getValue().get(0);
            }
            killMap.put(userId, totalScore);
        }
        return killMap;
    }

    private Map<Long, Long> getScoreMap(Map<Long, Double> killMap, WarriorConf warriorConf) {
        Map<Long, Long> retMap = new HashMap<Long, Long>();
        for (Long userId : killMap.keySet()) {
            if (userId.equals(UserInfo.NPC_USER)) {
                continue;
            } else {
                double dps = killMap.get(userId);
                // boss总血量
                long bossTotalHp = warriorConf.getHp();
                long addScore = 0;
                if (dps > 1) {
                    addScore = (int) bossTotalHp;
                } else if (dps > 0) {
                    addScore = (int) (bossTotalHp * dps);
                } else {
                    addScore = 0;
                }
                if (!retMap.containsKey(userId)) {
                    retMap.put(userId, 0l);
                }
                retMap.put(userId, retMap.get(userId) + addScore);
            }
        }
        return retMap;
    }

}
