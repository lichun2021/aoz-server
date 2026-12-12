package com.camelgames.expeditionwarserver.service.battle;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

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
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleWarriorData;
import com.camelgames.doomsdayserver.service.KillScoreManager;
import com.camelgames.doomsdayserver.service.battle.NpcBattleResult;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.service.ExpeditionArmyService;
import com.camelgames.expeditionwarserver.service.ExpeditionCityNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionMailService;
import com.camelgames.expeditionwarserver.service.ExpeditionOfflineMsgService;
import com.camelgames.expeditionwarserver.service.ExpeditionOptimizeManager;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.ExpeditionWarFlagService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.world.ExpeditionBattle;
import com.camelgames.expeditionwarserver.world.ExpeditionCityNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAlliance;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAllianceManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionBattleManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class ExpeditionBattleResultService {
    MyMessagePack msgpack = new MyMessagePack();
    GameStorageManager storageManager;
    public static ExpeditionBattleResultService instance;

    public ExpeditionBattleResultService() {
        instance = this;
    }

    public ExpeditionBattleResult processBattle(ExpeditionBattle battle) {
        battle = WorldExpeditionBattleManager.getInstance(battle.getWarId()).getBattleWrite(battle.getId());
        BattleData battleData = battle.getFinalBattleData();
        ExpeditionMapNode mapNode = ExpeditionMapNodeManager.getInstance(battle.getWarId()).getMapNodeWrite(battle.getNodeId());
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
        
        retreatUserIds = new HashSet<Long>(battleData.retreatedUserSoldiers.keySet());
        
        Set<Long> petStaminaUserIds = Sets.newHashSet();
        ArrayList<ExpeditionWarTroop> allTroops = new ArrayList<ExpeditionWarTroop>();
        // 生成参与的troopinfo和userid集合
        for (ExpeditionWarTroop troopInfo : ExpeditionBattleService.instance.getBattleJoinedTroopList(battle.getFinalBattleData())) {
            long userId = troopInfo.getUserId();
            if (userId != UserInfo.NPC_USER) {
                ExpeditionTroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
                allTroops.add(troopInfo);
                ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(userId);

                if (userInfo.hasAlliance() && allianceIds.contains(userInfo.getAllianceId())) {
                    allianceIds.add(userInfo.getAllianceId());
                }
                if (!userIds.contains(userId)) {
                    userIds.add(userId);
                    if (ExpeditionBattleService.instance.isEnemy(userId, mapNode)) {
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
        processTroopsInBattle(allTroops, fallSoldierMap ,survivedSoldierMap, mapNode, woundedSoliderMap, deathSoliderMap, attackers, battle, sosUserIds, heroWoundToSurvivedUserIds,heroWoundToSurvivedMap);
        Map<Long, Integer> powerLoseMap = processPowerLose(woundedSoliderMap, deathSoliderMap);

        BattleReport battleReport = createBattleReport(mapNode, battle);
//        Map<Long, Map<Integer, Integer>> killSoliderMap = processKilledSoldiersInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
        
        Map<Long, Map<Integer, Integer>> killSoliderMap = processKilledSoldiersInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = processKilledSoldiersPopInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap,
                deathSoliderMap);

        boolean kwfirst = false;
        boolean kwsecond = false;
        ExpeditionBattleResult result = new ExpeditionBattleResult(mapNode, battle, isAttackerWin, allTroops, userIds, attackers, defenders, powerLoseMap, beforeBattlePowerMap, battleReport,
                survivedSoldierMap, woundedSoliderMap, deathSoliderMap, killSoliderMap,killSoldierPopMap, retreatUserIds, sosUserIds, petStaminaUserIds, kwfirst, kwsecond, heroWoundToSurvivedMap);
        battle.delete();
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

    public Map<Long, Integer> getUserTroopPowers(List<ExpeditionWarTroop> troops) {
        Map<Long, Integer> powers = Maps.newHashMap();
        for (ExpeditionWarTroop troop : troops) {
            Integer power = powers.get(troop.getUserId());
            if (power == null) {
                power = 0;
            }
            power += WarriorConfManager.getInstance().getWarriorPower(troop.getSoldiers());
            powers.put(troop.getUserId(), power);
        }
        return powers;
    }

    public void sendQuickFightResult(long troopId, ExpeditionMapNode mapNode, boolean isAttackerWin) {
        Set<Long> watcherIds = Sets.newHashSet(WorldExpeditionMapManager.instance.findWatchersWithNode(mapNode));
        ExpeditionOptimizeManager.sendSendQuickFightBattleResult(watcherIds, troopId, isAttackerWin);
    }

    public void processPvpResult(ExpeditionBattleResult battleResult) {
        ExpeditionMapNode mapNode = battleResult.mapNode;
        ExpeditionBattle battle = battleResult.battle;
        boolean isAttackerWin = battleResult.isAttackerWin;
        ArrayList<ExpeditionWarTroop> troops = battleResult.troops;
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
        
        Map<Long, List<Integer>> userItemGidsMap = ExpeditionBattleService.instance.getBattleItemGidsFromBattleResult(battleResult);
        Map<Long, List<Integer>> userBattleBuffsMap = ExpeditionBattleService.instance.getBattleBuffsFromBattleResult(battleResult);
        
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
        for (ExpeditionWarTroop troop : troops) {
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

        ExpeditionOptimizeManager.sendGetBattleResultMessage(battle, battleResult);
        Map<Long, Integer> killScore = calcKillScore(userIds, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, mapNode.isCity());
        
        List<ExpeditionWarTroop> attackerTroops = new ArrayList<ExpeditionWarTroop>();
        List<ExpeditionWarTroop> defenderTroops = new ArrayList<ExpeditionWarTroop>();
        
        LoggerService.debug("processPvpResult battleResult.troops size :{},attackers:{},defenders:{}",battleResult.troops.size(),battleResult.attackers,battleResult.defenders);
        for (ExpeditionWarTroop troopInfo : battleResult.troops) {
            if (battleResult.attackers.contains(troopInfo.getUserId())) {
            	attackerTroops.add(troopInfo);
            }
            if (battleResult.defenders.contains(troopInfo.getUserId())) {
            	defenderTroops.add(troopInfo);
            }
        }
        
        for(ExpeditionWarTroop attackerTroop : attackerTroops) {
        	if(attackerTroop.getItemGids() != null && attackerTroop.getItemGids().size() > 0) {
        		List<Integer> afterJoinItemGids = Lists.newArrayList();
        		for(Integer itemGid : attackerTroop.getItemGids()) {
        			if(itemGid > 0 ) {
        				itemGid = itemGid * -1;
        				afterJoinItemGids.add(itemGid);
        			}
        		}
        		attackerTroop.setItemGids(afterJoinItemGids);
        		ExpeditionTroopService.instance.update(attackerTroop);
        		LoggerService.debug("Expedition Battle user:{},itemGids:{}",attackerTroop.getUserId(),attackerTroop.getItemGids());
        	}
        }
        for(ExpeditionWarTroop defenderTroop : defenderTroops) {
        	if(defenderTroop.getItemGids() != null && defenderTroop.getItemGids().size() > 0) {
        		List<Integer> afterJoinItemGids = Lists.newArrayList();
        		for(Integer itemGid : defenderTroop.getItemGids()) {
        			if(itemGid > 0 ) {
        				itemGid = itemGid * -1;
        				afterJoinItemGids.add(itemGid);
        			}
        		}
        		defenderTroop.setItemGids(afterJoinItemGids);
        		ExpeditionTroopService.instance.update(defenderTroop);
        		LoggerService.debug("Expedition Battle user:{},itemGids:{}",defenderTroop.getUserId(),defenderTroop.getItemGids());
        	}
        }

        createPvpMail(mapNode, burningBuild, battle.isQuickFight(), isAttackerWin, userIds, attackers, defenders, powerLoseMap, battleReport, survivedSoldierMap, woundedSoliderMap, deathSoliderMap,
                killSoliderMap, killSoldierPopMap, robResMap, battleResult, increasePetXpMap,userItemGidsMap, userBattleBuffsMap);

        for (long defenderId : defenders) {
            ExpeditionOfflineMsgService.instance.pushOffline(defenderId, NoticeType.AttackEnd, 0);
        }
        ExpeditionWarFlagService.instance.changeScore(mapNode.getWarId(), killScore);
        for (long userId : userIds) {
            if (userId == UserInfo.NPC_USER || userId == UserInfo.NO_USER)
                continue;
            WorldExpeditionUserManager.getInstance().refreshUser(userId);
            ExpeditionWarFlagService.instance.logBattleLog(userId, mapNode, woundedSoliderMap, killSoliderMap);
        }
        if (isAttackerWin) {
            ExpeditionWarFlagService.instance.sendTicker(attackers);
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

    private void createPvpMail(ExpeditionMapNode mapNode, BurningBuild burningBuild, boolean isQuickFight, boolean isAtkWin, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            Map<Long, Integer> powerLoseMap, BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoldierPopMap,Map<Long, List<Integer>> robResMap, ExpeditionBattleResult battleResult,
            Map<Long, Integer> increasePetXpMap,Map<Long, List<Integer>> userItemGidsMap,Map<Long, List<Integer>> userBattleBuffsMap) {
        Map<Long, PvpUser> attackerMap = Maps.newHashMap();
        Map<Long, PvpUser> defenderMap = Maps.newHashMap();
        for (long userId : userIds) {
            WorldExpeditionUser uInfo = WorldExpeditionUserManager.getInstance().getUserRead(userId);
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
            pvpUser.setTechs(ExpeditionBattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
            pvpUser.setTitanBattleInfo(ExpeditionBattleService.instance.getTitanBattleInfoFromBattleResult(battleResult, userId));
            pvpUser.setTitanSkinInfo(ExpeditionBattleService.instance.getTitanSkinInfoFromBattleResult(battleResult, userId));
            pvpUser.setFightBattleInfo(ExpeditionBattleService.instance.getFighterBattleInfoFromBattleResult(battleResult, userId));
            pvpUser.setNodeId(uInfo.getCityNodeId());
            pvpUser.setNodex(ExpeditionMapNode.idToX(uInfo.getCityNodeId()));
            pvpUser.setNodey(ExpeditionMapNode.idToY(uInfo.getCityNodeId()));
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
                WorldExpeditionAlliance worldAlliance = WorldExpeditionAllianceManager.getInstance().getAllianceRead(uInfo.getAllianceId());
                if (worldAlliance != null) {
                    pvpUser.setAllianceFullName(worldAlliance.getName());
                    pvpUser.setAllianceShortName(worldAlliance.getShortName());
                    pvpUser.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
                }
            }
            pvpUser.setStatues(uInfo.getStatues());
            if(userItemGidsMap.containsKey(userId)) {
            	pvpUser.expeditionItemGids = userItemGidsMap.get(userId);
            }
            if(userBattleBuffsMap.containsKey(userId)) {
            	pvpUser.expeditionBattleBuffs = userBattleBuffsMap.get(userId);
            }
        }

        Map<Integer, Integer> totalRobRes = Maps.newHashMap();
        for (long userId : attackers) {
            if (robResMap != null && robResMap.containsKey(userId)) {
                Map<Integer, Integer> robMap = GameUtility.convertIntListToMap(robResMap.get(userId));
                totalRobRes = GameUtility.add(totalRobRes, robMap);
            }
        }

        ExpeditionMailService.instance.sendPvpMail(userIds, mapNode, burningBuild, isQuickFight, isAtkWin, battleReport, attackerMap, defenderMap, totalRobRes, false, increasePetXpMap, battleResult.heroWoundToSurvivedMap);
    }

    public void processTroopsInBattle(List<ExpeditionWarTroop> allTroops, Map<Long, Map<Integer, Integer>> fallSoldiers,Map<Long, Map<Integer, Integer>> allSurvivedSoldiers, ExpeditionMapNode mapNode,
            Map<Long, Map<Integer, Integer>> allWoundedSolider, Map<Long, Map<Integer, Integer>> allDeadSolider, Set<Long> attackers, ExpeditionBattle battle, Set<Long> sosUserIds,Set<Long> heroWoundToSurvivedUserIds,Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        Map<Long, Map<Integer, Integer>> allUserSoldiers = new LinkedHashMap<Long, Map<Integer, Integer>>();
        int attackerPower = 0;
        int defenderPower = 0;
        for (ExpeditionWarTroop troopInfo : allTroops) {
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
            ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(entry.getKey());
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
        for (ExpeditionWarTroop troopInfo : allTroops) {
            troopInfo.setSoldiers(allSurvivedSoldiers.remove(troopInfo.getUserId()));
            ExpeditionTroopService.instance.update(troopInfo);
        }
    }
    
    /**
     * 英雄技能 伤兵转活兵
     * @param attackUserId
     * @param heroWoundToSurvivedRateMap
     * @param heroWoundToSurvivedUserIds
     * @param mapNode
     */
    private void computeHeroWoundToSurvivedRateMap(long attackUserId, Map<Long, Double> heroWoundToSurvivedRateMap, Set<Long> heroWoundToSurvivedUserIds, ExpeditionMapNode mapNode) {
        double addWoundedRate = (ExpeditionService.instance.getUserEffectValue(attackUserId, TechEffectType.recoverWound) / ConstantConfig.base_percent_value);
        if (addWoundedRate > 0) {
            heroWoundToSurvivedRateMap.put(attackUserId, addWoundedRate);
            LoggerService.debug("user {} skillatk heroSso attack mapNode {} success, woundRate {}", attackUserId, mapNode.getId(), addWoundedRate);
            heroWoundToSurvivedUserIds.add(attackUserId);
        }
    }

    public void processSoldiersInBattle(ExpeditionUserInfo userInfo, Map<Integer, Integer> allSoldiers, Map<Integer, Integer> survivedSoldiers, ExpeditionMapNode mapNode,
            Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deadSoldiers, double powerRate, Set<Long> attackers, ExpeditionBattle battle, Set<Long> sosUserIds,
            Map<Long, Double> heroWoundToSurvivedRateMap,Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        BattleCharacter battleChar = null;
        if (ExpeditionBattleService.instance.isEnemy(userInfo, mapNode)) {
            battleChar = BattleCharacter.attack;
        } else if (userInfo.getId() == mapNode.getUserId() && mapNode.isCity()) {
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

    public void processWoundedSoldiers(ExpeditionUserInfo userInfo, Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deadSoldiers) {
        int hospitalCapacity = Integer.MAX_VALUE;
        List<Integer> allGid = new ArrayList<Integer>(WarriorConfManager.getInstance().getWarriorConfMap().keySet());
        Map<Integer, Integer> woundedToDead = new HashMap<Integer, Integer>();
        List<Integer> processedGid = new ArrayList<Integer>();
        for (int level = 99; level >= 0; level--) {
            List<Integer> currentGids = new ArrayList<Integer>();
            for (Integer gid : allGid) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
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
        ExpeditionArmyService.instance.addWoundedSoldiers(userInfo, woundedSoldiers);
        // todo 如果woundedToDead.size>0, 需要发邮件
    }

    // 战斗引擎算出来的杀兵数和战斗结果算出来的杀兵数是不一致的，一个是真实的杀兵，一个是要算拆损存活的，所以用一个比值重算一遍
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersInBattle(ExpeditionBattle battle, Set<Long> attackers, Map<Long, Map<Integer, Integer>> survivedSoldierMap,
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
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersPopInBattle(ExpeditionBattle battle, Set<Long> attackers,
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

    private BurningBuild damageMapNode(Map<Long, Map<Integer, Integer>> attackerSoldiers, ExpeditionMapNode mapNode, BattleReport battleReport, long attackTotalPower) {
        BurningBuild burningBuild = null;
        if (mapNode.isCity()) {
            ExpeditionCityNode cityNode = (ExpeditionCityNode) mapNode;
            ExpeditionUserInfo userInfo = ExpeditionService.instance.findExpeditionUser(cityNode.getUserId());
            burningBuild = ExpeditionCityNodeService.instance.damage(userInfo);
        }
        return burningBuild;
    }

    private BattleReport createBattleReport(ExpeditionMapNode mapNode, ExpeditionBattle battle) {
        List<BattleTroopData> joinedTroopDataList = battle.getFinalBattleData().joinedTroopDataList;
        BattleTroopData defendTroop = null;
        for (BattleTroopData troopData : joinedTroopDataList) {
            if (!ExpeditionBattleService.instance.isEnemy(troopData.userId, mapNode)) {
                defendTroop = troopData;
                break;
            }
        }
        if (defendTroop == null) {
            return null;
        }
        BattleData battleData = ExpeditionBattleService.instance.createInitBattleData(mapNode, battle);
        battleData.marchingTroops = joinedTroopDataList;
        battleData.retreatUsers = battle.getRetreatUsers();
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        battleData.attackerLastPathX = battle.getFirstAttackerPosX();
        battleData.attackerLastPathY = battle.getFirstAttackerPosY();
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
            Map<Long, Map<Integer, Integer>> woundedSoliderMap, Set<Long> attackers, Set<Long> defenders, boolean battleInCity) {
        Map<Long, Integer> map = Maps.newHashMap();
        for (long userId : userIds) {
            if (userId == UserInfo.NPC_USER || userId == UserInfo.NO_USER)
                continue;
            int score = 0;
            try {
                float killScore = 0;
                Map<Integer, Integer> allDeathSoldiers = Maps.newHashMap();
                float rate = KillScoreManager.calcExpeditionKillSoliderRate(userId, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, 1.0f, allDeathSoldiers, false);
                for (Entry<Integer, Integer> ent : allDeathSoldiers.entrySet()) {
                    WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                    if (conf != null) {
                        killScore += conf.getPower() * ent.getValue();
                    }
                }
                score = (int) (killScore * rate * GlobalConf.instance.getExpeditionWarKillScoreRatio1() / 1000);
                if (battleInCity) {
                    score = score * GlobalConf.instance.getExpeditionWarKillScoreRatio2() / 100;
                }
            } catch (Exception e) {
                LoggerService.error("ExpeditionBattleResultService.recordKillScore error.", e);
            }
            map.put(userId, score);
        }
        return map;
    }

    public NpcBattleResult processActivityNpcResult(ExpeditionBattle battle, ExpeditionBattleResult battleResult, NpcConf conf) {
        Map<Integer, Double> bossLeftHpMap = getNpcLeftHp(battle);
        Map<Long, Double> userDamageMap = getNpcBattleUserDamageMap(battle);
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(conf.getSoldierGid());
        Map<Long, Long> damageScoreMap = getScoreMap(userDamageMap, warriorConf);
        NpcBattleResult npcBattleResult = new NpcBattleResult();
        npcBattleResult.bossLeftHpMap = bossLeftHpMap;
        npcBattleResult.userDamageMap = userDamageMap;
        npcBattleResult.wrriorConf = warriorConf;
        npcBattleResult.damageScoreMap = damageScoreMap;
        return npcBattleResult;
    }

    protected Map<Integer, Double> getNpcLeftHp(ExpeditionBattle battle) {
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

    private Map<Long, Double> getNpcBattleUserDamageMap(ExpeditionBattle battle) {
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
                    addScore = bossTotalHp;
                } else if (dps > 0) {
                    addScore = (long) (bossTotalHp * dps);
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
