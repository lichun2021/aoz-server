package com.camelgames.survialwarserver.service.battle;

import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.NpcConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarKillConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarMonsterConfig;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleWarriorData;
import com.camelgames.doomsdayserver.service.KillScoreManager;
import com.camelgames.doomsdayserver.service.battle.NpcBattleResult;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeMonster;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalArmyService;
import com.camelgames.survialwarserver.service.SurvivalMailService;
import com.camelgames.survialwarserver.service.SurvivalOptimizeManager;
import com.camelgames.survialwarserver.service.SurvivalRewardService;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.service.SurvivalWarFlagService;
import com.camelgames.survialwarserver.service.SurvivalWarMapService;
import com.camelgames.survialwarserver.world.SurvivalBattle;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.WorldSurvivalAlliance;
import com.camelgames.survialwarserver.world.WorldSurvivalAllianceManager;
import com.camelgames.survialwarserver.world.WorldSurvivalBattleManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMapManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.JsonUtils;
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

public class SurvivalBattleResultService {
    MyMessagePack msgpack = new MyMessagePack();
    GameStorageManager storageManager;
    public static SurvivalBattleResultService instance;

    public SurvivalBattleResultService() {
        instance = this;
    }

    public SurvivalBattleResult processBattle(SurvivalBattle battle) {
        battle = WorldSurvivalBattleManager.getInstance(battle.getWarId()).getBattleWrite(battle.getId());
        BattleData battleData = battle.getFinalBattleData();
        SurvivalMapNode mapNode = SurvivalMapNodeManager.getInstance(battle.getWarId()).getMapNodeWrite(battle.getNodeId());
        mapNode.setInBattle(false);
        mapNode.needSync();
        mapNode.update();

        List<Long> userIds = new ArrayList<Long>();
        Set<Long> retreatUserIds = Sets.newHashSet();
        Set<Long> attackers = Sets.newHashSet();
        Set<Long> defenders = Sets.newHashSet();
        List<Long> allianceIds = new ArrayList<Long>();
        // 打点
        Set<Long> atkAlliIds = Sets.newHashSet();
        // 打点
        Set<Long> dfdAlliIds = Sets.newHashSet();
        // 剩余兵处理
        Map<Long, Map<Integer, Integer>> fallSoldierMap = computeFallSoldierMap(battleData.scores);
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> deathSoliderMap = Maps.newHashMap();
        boolean isAttackerWin = battleData.attackerWin;
        
        retreatUserIds = new HashSet<Long>(battleData.retreatedUserSoldiers.keySet());

        Set<Long> petStaminaUserIds = Sets.newHashSet();
        Map<Long, Map<Integer, Integer>> joinedSoldierMap = Maps.newHashMap();
        Map<Long, Long> allTroops = Maps.newHashMap();
        for (BattleTroopData troopData : battle.getFinalBattleData().joinedTroopDataList) {
            Map<Integer, Integer> soldierMap = new HashMap<>();
            for (BattleTroopWarriorData wd : troopData.warriors) {
                for (Map.Entry<Integer, Double> soldierEntry : wd.soldiers.entrySet()) {
                    GameUtility.add(soldierMap, soldierEntry.getKey(), soldierEntry.getValue().intValue());
                }
                joinedSoldierMap.put(troopData.userId, soldierMap);
                long userId = troopData.userId;
                long troopId = troopData.troopId;
                allTroops.put(userId, troopId);
                
                if (userId > 0) {
                    WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
                    if (user.hasAlliance() && !allianceIds.contains(user.getAllianceId())) {
                        allianceIds.add(user.getAllianceId());
                    }
                    if (!userIds.contains(userId)) {
                        userIds.add(userId);
                    }
                    if (SurvivalBattleService.instance.isEnemy(userId, mapNode)) {
                        attackers.add(userId);
                        if (user.hasAlliance()) {
                            atkAlliIds.add(user.getAllianceId());
                        }
                    } else {
                        defenders.add(userId);
                        if (user.hasAlliance()) {
                            dfdAlliIds.add(user.getAllianceId());
                        }
                    }
                } else {
                	if (!userIds.contains(userId)) {
                        userIds.add(userId);
                    }
                    defenders.add(userId);
                }
            }
        }
        Set<Long> sosUserIds = Sets.newHashSet();
        
        Set<Long> heroWoundToSurvivedUserIds = Sets.newHashSet();
        Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap = Maps.newHashMap();//伤转活
        LoggerService.logNodeBattle(battle.getWarId(), battleData, mapNode, joinedSoldierMap, attackers, defenders, atkAlliIds, dfdAlliIds, allianceIds);
        Map<Long, Integer> beforeBattlePowerMap = getUserTroopPowers(joinedSoldierMap);
        List<SurvivalWarTroop> troops = processTroopsInBattle(joinedSoldierMap, fallSoldierMap,survivedSoldierMap, mapNode, woundedSoliderMap, deathSoliderMap, attackers, battle,
                sosUserIds, heroWoundToSurvivedUserIds, heroWoundToSurvivedMap, allTroops);
        Map<Long, Integer> powerLoseMap = processPowerLose(woundedSoliderMap, deathSoliderMap);

        BattleReport battleReport = createBattleReport(mapNode, battle);
        Map<Long, Map<Integer, Integer>> killSoliderMap = processKilledSoldiersInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = processKilledSoldiersPopInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);


        boolean kwfirst = false;
        boolean kwsecond = false;
        SurvivalBattleResult result = new SurvivalBattleResult(mapNode, battle, isAttackerWin, troops, userIds, attackers, defenders, powerLoseMap, beforeBattlePowerMap, battleReport,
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

    public Map<Long, Integer> getUserTroopPowers(Map<Long, Map<Integer, Integer>> troops) {
        Map<Long, Integer> powers = Maps.newHashMap();
        for (Entry<Long, Map<Integer, Integer>> entry : troops.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, Integer> soldiers = entry.getValue();
            Integer power = powers.get(userId);
            if (power == null) {
                power = 0;
            }
            power += WarriorConfManager.getInstance().getWarriorPower(soldiers);
            powers.put(userId, power);
        }
        return powers;
    }

    public void sendQuickFightResult(long troopId, SurvivalMapNode mapNode, boolean isAttackerWin) {
        Set<Long> watcherIds = Sets.newHashSet(WorldSurvivalMapManager.instance.findWatchersWithNode(mapNode));
        SurvivalOptimizeManager.sendSendQuickFightBattleResult(watcherIds, troopId, isAttackerWin);
    }

    public void processPvpResult(SurvivalBattleResult battleResult) {
        SurvivalMapNode mapNode = battleResult.mapNode;
        SurvivalBattle battle = battleResult.battle;
        boolean isAttackerWin = battleResult.isAttackerWin;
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

        SurvivalOptimizeManager.sendGetBattleResultMessage(battle, battleResult);
        
        Map<Long, List<Integer>> userItemGidsMap = SurvivalBattleService.instance.getBattleItemGidsFromBattleResult(battleResult);
        Map<Long, List<Integer>> userNodeBuffsMap = SurvivalBattleService.instance.getBattleNodeBuffsFromBattleResult(battleResult);

        Map<Long, Integer> killEnemyScores = this.calcKillScore(userIds, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders); // 战斗积分,杀敌
        Map<Long, Integer> v2 = Maps.newHashMap(); // 终结连胜加成
        Map<Long, Integer> v3 = Maps.newHashMap(); // 连续胜利次数
        Map<Long, Integer> v4 = Maps.newHashMap(); // 连胜加成 积分
        Map<Long, Integer> v5 = Maps.newHashMap(); // 连胜记录被终结
        Map<Long, Boolean> v6 = Maps.newHashMap(); // 当前连胜周期内，重复进攻某一玩家，战报内增加提示
                                                   // "当前连胜周期内，重复进攻将不会累计连胜次数"
        
        for (Entry<Long, Integer> ent : killEnemyScores.entrySet()) {
            SurvivalRewardService.instance.giveReward(ent.getKey(), GlobalType.survivalScore.id(), 0, ent.getValue());
        }
        
        List<SurvivalWarTroop> attackerTroops = new ArrayList<SurvivalWarTroop>();
        List<SurvivalWarTroop> defenderTroops = new ArrayList<SurvivalWarTroop>();
        
        LoggerService.debug("processPvpResult battleResult.troops size :{},attackers:{},defenders:{}",battleResult.troops.size(),battleResult.attackers,battleResult.defenders);
        for (SurvivalWarTroop troopInfo : battleResult.troops) {
            if (battleResult.attackers.contains(troopInfo.getUserId())) {
            	attackerTroops.add(troopInfo);
            }
            if (battleResult.defenders.contains(troopInfo.getUserId())) {
            	defenderTroops.add(troopInfo);
            }
        }
        for(SurvivalWarTroop attackerTroop : attackerTroops) {
        	if(attackerTroop.getItemGids() != null && attackerTroop.getItemGids().size() > 0) {
        		List<Integer> afterJoinItemGids = Lists.newArrayList();
        		for(Integer itemGid : attackerTroop.getItemGids()) {
        			if(itemGid > 0 ) {
        				itemGid = itemGid * -1;
        				afterJoinItemGids.add(itemGid);
        				int gid = Math.abs(itemGid);
            			SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(gid);
            			SurvivalWarFlagUser flagUser = SurvivalWarFlagService.instance.findFlagUser(attackerTroop.getUserId(), attackerTroop.getWarId());
            			flagUser.addItemScore(itemConf.getAddPoints());
                        SurvivalWarFlagService.instance.update(flagUser);
                        WorldSurvivalWarManager.getInstance().refreshUserScore(flagUser);
                        WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(attackerTroop.getWarId());
                        SurvivalWarFlagService.instance.changeTaskScore(attackerTroop.getUserId(), itemConf.getAddPoints(), worldSurvivalWar);
        			}
        		}
        		attackerTroop.setItemGids(afterJoinItemGids);
        		SurvivalTroopService.instance.update(attackerTroop);
        		LoggerService.debug("survival Battle user:{},itemGids:{}",attackerTroop.getUserId(),attackerTroop.getItemGids());
        	}
        }
        for(SurvivalWarTroop defenderTroop : defenderTroops) {
        	if(defenderTroop.getItemGids() != null && defenderTroop.getItemGids().size() > 0) {
        		List<Integer> afterJoinItemGids = Lists.newArrayList();
        		for(Integer itemGid : defenderTroop.getItemGids()) {
        			if(itemGid > 0 ) {
        				itemGid = itemGid * -1;
        				afterJoinItemGids.add(itemGid);
        				int gid = Math.abs(itemGid);
            			SurvivalWarItemConf itemConf = ConfigManager.getInstance().getSurvivalWarItemConfMap().get(gid);
            			SurvivalWarFlagUser flagUser = SurvivalWarFlagService.instance.findFlagUser(defenderTroop.getUserId(), defenderTroop.getWarId());
            			flagUser.addItemScore(itemConf.getAddPoints());
                        SurvivalWarFlagService.instance.update(flagUser);
                        WorldSurvivalWarManager.getInstance().refreshUserScore(flagUser);
                        WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarRead(defenderTroop.getWarId());
                        SurvivalWarFlagService.instance.changeTaskScore(defenderTroop.getUserId(), itemConf.getAddPoints(), worldSurvivalWar);
        			}
        		}
        		defenderTroop.setItemGids(afterJoinItemGids);
        		SurvivalTroopService.instance.update(defenderTroop);
        		LoggerService.debug("survival Battle user:{},itemGids:{}",defenderTroop.getUserId(),defenderTroop.getItemGids());
        	}
        }

        createPvpMail(mapNode, null, battle.isQuickFight(), isAttackerWin, userIds, attackers, defenders, powerLoseMap, battleReport, survivedSoldierMap, woundedSoliderMap,
                deathSoliderMap,killSoliderMap,killSoldierPopMap, robResMap, battleResult, increasePetXpMap, killEnemyScores, v2, v3, v4, v5, v6, userItemGidsMap,userNodeBuffsMap);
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

    private void createPvpMail(SurvivalMapNode mapNode, BurningBuild burningBuild, boolean isQuickFight, boolean isAtkWin, List<Long> userIds, Set<Long> attackers, Set<Long> defenders,
            Map<Long, Integer> powerLoseMap, BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap, 
            Map<Long, Map<Integer, Integer>> killSoldierPopMap,Map<Long, List<Integer>> robResMap, SurvivalBattleResult battleResult,
            Map<Long, Integer> increasePetXpMap, Map<Long, Integer> killEnemyScores, Map<Long, Integer> v2Map, Map<Long, Integer> v3Map, Map<Long, Integer> v4Map, Map<Long, Integer> v5Map,
            Map<Long, Boolean> v6Map,Map<Long, List<Integer>> userItemGidsMap,Map<Long, List<Integer>> userNodeBuffsMap) {
        Map<Long, PvpUser> attackerMap = Maps.newHashMap();
        Map<Long, PvpUser> defenderMap = Maps.newHashMap();
        int attckerKillPop = 0;
        int defenderKillPop = 0;
        String attackerKillNo1 = "";//进攻杀敌最多的玩家
        String defenderKillNo1 = "";//防守方杀敌最多的玩家
        int attackerKillNo1Count = 0;
        int defenderKillNo1Count = 0;
        int attackerServerId = 0;
        int defenderServerId = 0;
        String attackerAlliShortName = "";
        String defenderAlliShortName = "";
        boolean isDefenderMonster = false;
        SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        int notictTotalPop = constantConf.getNoticeKillCount();
        WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().getWarWrite(mapNode.getWarId());
        for (long userId : userIds) {
        	LoggerService.debug("createPvpMail userId:{},attackers:{},defends:{},userItemGidsMap:{},userNodeBuffsMap:{}",userId,attackers,defenders,userItemGidsMap,userNodeBuffsMap);
            PvpUser pvpUser = new PvpUser();
            pvpUser.setUserId(userId);
            if (attackers.contains(userId))
                attackerMap.put(pvpUser.getUserId(), pvpUser);
            else
                defenderMap.put(pvpUser.getUserId(), pvpUser);
            pvpUser.setPowerLose(powerLoseMap.get(userId));
            // 设置战斗数据详细信息
            pvpUser.addSurvived(survivedSoliderMap.get(userId));
            pvpUser.addWounded(woundedSoliderMap.get(userId));
            pvpUser.addDeath(deathSoliderMap.get(userId));
            pvpUser.addKill(killSoliderMap.get(userId));
            pvpUser.addKillPop(killSoldierPopMap.get(userId));
            pvpUser.setTechs(SurvivalBattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
            pvpUser.setTitanBattleInfo(SurvivalBattleService.instance.getTitanBattleInfoFromBattleResult(battleResult, userId));
            pvpUser.setTitanSkinInfo(SurvivalBattleService.instance.getTitanSkinInfoFromBattleResult(battleResult, userId));
            pvpUser.setFightBattleInfo(SurvivalBattleService.instance.getFighterBattleInfoFromBattleResult(battleResult, userId));
            
            
            if (killEnemyScores.containsKey(userId) && userId > 0) {
                int score = killEnemyScores.get(userId);
                pvpUser.setLegendV1(score);
            }
            
            if (userId > 0) {
                WorldSurvivalUser uInfo = WorldSurvivalUserManager.getInstance().getUserRead(userId);
                if (uInfo == null)
                    continue;
                long allianceBaseNodeId = worldSurvivalWar.getAllianceBaseNodeId(uInfo.getAllianceId());
                pvpUser.setSurvivalNodeId(allianceBaseNodeId);
                pvpUser.setServerId(uInfo.getServerId());
                pvpUser.setAllianceId(uInfo.getAllianceId());
                pvpUser.setFullData(1);
                pvpUser.setUserName(uInfo.getName());
                pvpUser.setUserSysIcon(uInfo.getSystemIcon());
                pvpUser.setUserCusIcon(uInfo.getCustomIcon());
                pvpUser.setIconBox(uInfo.getIconBox());
                
                if (uInfo.hasAlliance()) {
                    WorldSurvivalAlliance worldAlliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(uInfo.getAllianceId());
                    if (worldAlliance != null) {
                        pvpUser.setAllianceFullName(worldAlliance.getName());
                        pvpUser.setAllianceShortName(worldAlliance.getShortName());
                        pvpUser.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
                    }
                    int pop = 0;
                    if(killSoldierPopMap.get(userId) != null && killSoldierPopMap.get(userId).values() != null) {
                    	pop = killSoldierPopMap.get(userId).values().stream().mapToInt(Integer::intValue).sum();
                    }
                    
                    //计算是否发送跑马灯
                    if(attackers.contains(userId)) {
                    	attckerKillPop += pop;
                    	if(pop > attackerKillNo1Count) {
                    		attackerKillNo1 = uInfo.getName();
                    		attackerKillNo1Count = pop;
                    	}
                    	attackerAlliShortName = worldAlliance.getShortName();
                    	attackerServerId = worldAlliance.getServerId();
                    }else {
                    	defenderKillPop += pop;
                    	if(pop > defenderKillNo1Count) {
                    		defenderKillNo1 = uInfo.getName();
                    		defenderKillNo1Count = pop;
                    	}
                    	defenderAlliShortName = worldAlliance.getShortName();
                    	defenderServerId = worldAlliance.getServerId();
            		}
                    
                }
                pvpUser.setStatues(uInfo.getStatues());
                if(userItemGidsMap.containsKey(userId)) {
                	pvpUser.survivalItemGids = userItemGidsMap.get(userId);
                }
            } else {
                SurvivalWarNodeMonster monster = SurvivalWarMapService.instance.findMonster(userId * -1);
                int gid = monster.getGid();
                SurvivalWarMonsterConfig conf = ConfigManager.getInstance().getSurvivalWarMonsterConfigMap().get(gid);
                if (conf == null) {
                    continue;
                }
                pvpUser.setFullData(1);
                pvpUser.setUserName(conf.getName());
                pvpUser.setUserSysIcon(conf.getIcon());
                pvpUser.setSurvivalNodeId(monster.getNodeId());
                isDefenderMonster = true;
            }
            if(userNodeBuffsMap.containsKey(userId)) {
            	pvpUser.survivalNodeBuffs = userNodeBuffsMap.get(userId);
            }
        }
        
        LoggerService.debug("createPvpMail isDefenderMonster:{},attckerKillPop:{},defenderKillPop:{},lastSyncTime:{},isAttackerWin:{},confMin:{}",isDefenderMonster,attckerKillPop,defenderKillPop,worldSurvivalWar.getLastBigBattleNoticeTime(),isAtkWin,constantConf.getNoticeKillTime());
        if(!isDefenderMonster && attckerKillPop + defenderKillPop >= notictTotalPop
        		&& Time.nowLong()-worldSurvivalWar.getLastBigBattleNoticeTime() > constantConf.getNoticeKillTime() * Time.Minute) {
        	if(isAtkWin) {
        		SurvivalWarFlagService.instance.sendTicker(mapNode.getWarId(), TickerNoticeType.SWBigBattleAttackWin, attackerKillNo1, attackerAlliShortName,
                        defenderAlliShortName, String.valueOf(attackerServerId), String.valueOf(defenderServerId), String.valueOf(mapNode.getId()));
        	}else {
        		SurvivalWarFlagService.instance.sendTicker(mapNode.getWarId(), TickerNoticeType.SWBigBattleDefendWin, defenderKillNo1, defenderAlliShortName,
                        attackerAlliShortName, String.valueOf(defenderServerId), String.valueOf(attackerServerId), String.valueOf(mapNode.getId()));
			}
        	worldSurvivalWar.setLastBigBattleNoticeTime(Time.nowLong());
        	worldSurvivalWar.update();
        }
        
        Map<Integer, Integer> totalRobRes = Maps.newHashMap();
        SurvivalMailService.instance.sendPvpMail(userIds, mapNode, burningBuild, isQuickFight, isAtkWin, battleReport, attackerMap, defenderMap, totalRobRes, false, increasePetXpMap, v6Map,battleResult.heroWoundToSurvivedMap);
    }

    public List<SurvivalWarTroop> processTroopsInBattle(Map<Long, Map<Integer, Integer>> allUserSoldiers, Map<Long, Map<Integer, Integer>> fallSoldiers,
                                   Map<Long, Map<Integer, Integer>> allSurvivedSoldiers,
                                      SurvivalMapNode mapNode, Map<Long, Map<Integer, Integer>> allWoundedSolider, Map<Long, Map<Integer, Integer>> allDeadSolider,
                                      Set<Long> attackers, SurvivalBattle battle, Set<Long> sosUserIds, Set<Long> heroWoundToSurvivedUserIds,
                                      Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap, Map<Long, Long> allTroops) {
        List<SurvivalWarTroop> troops = new ArrayList<>();
//        Map<Long, Map<Integer, Integer>> allUserSoldiers = new LinkedHashMap<Long, Map<Integer, Integer>>();
        int attackerPower = 0;
        int defenderPower = 0;
//        for (SurvivalWarTroop troopInfo : allTroops) {
//            Map<Integer, Integer> soldiers = allUserSoldiers.get(troopInfo.getUserId());
//            Map<Integer, Integer> soldiers2 = troopInfo.getSoldiers();
//            soldiers = GameUtility.add(soldiers, soldiers2);
//            allUserSoldiers.put(troopInfo.getUserId(), soldiers);
//            troopInfo.setSoldiers(null);
//        }
        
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
            long userId = entry.getKey();
            Map<Integer, Integer> userSoldiers = entry.getValue();
            Map<Integer, Integer> survivedSoldiers = allSurvivedSoldiers.get(userId);
            if (survivedSoldiers == null) {
                survivedSoldiers = Maps.newHashMap();
                allSurvivedSoldiers.put(userId, survivedSoldiers);
            }

            Map<Integer, Integer> deadSoldiers = allDeadSolider.get(userId);
            if (deadSoldiers == null) {
                deadSoldiers = Maps.newHashMap();
                allDeadSolider.put(userId, deadSoldiers);
            }

            Map<Integer, Integer> woundedSoldiers = allWoundedSolider.get(userId);
            if (woundedSoldiers == null) {
                woundedSoldiers = Maps.newHashMap();
                allWoundedSolider.put(userId, woundedSoldiers);
            }
            SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(userId);
            processSoldiersInBattle(userInfo, userSoldiers, survivedSoldiers, mapNode, woundedSoldiers, deadSoldiers, powerRate, attackers, battle, sosUserIds,
                        heroWoundToSurvivedRateMap ,heroWoundToSurvivedMap);
        }
        allSurvivedSoldiers = Maps.newHashMap(allSurvivedSoldiers);
        for (Entry<Long, Long> entry : allTroops.entrySet()) {
            long userId = entry.getKey();
            if (userId > 0) {
                long troopId = entry.getValue();
                SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
                if (troopInfo != null) {
                    troopInfo.setSoldiers(allSurvivedSoldiers.remove(userId));
                    SurvivalTroopService.instance.update(troopInfo);
                    troops.add(troopInfo);
                }
            } else {
                SurvivalWarNodeMonster monster = SurvivalWarMapService.instance.findMonster(userId * -1);
                if (monster != null) {
                    monster.setSoldierMap(allSurvivedSoldiers.remove(userId));
                    SurvivalWarMapService.instance.update(monster);
                }
            }
        }
        return troops;
    }
    
    /**
     * 英雄技能 伤兵转活兵
     * @param attackUserId
     * @param heroWoundToSurvivedRateMap
     * @param heroWoundToSurvivedUserIds
     * @param mapNode
     */
    private void computeHeroWoundToSurvivedRateMap(long attackUserId, Map<Long, Double> heroWoundToSurvivedRateMap, Set<Long> heroWoundToSurvivedUserIds, SurvivalMapNode mapNode) {
        double addWoundedRate = (SurvivalService.instance.getUserEffectValue(attackUserId, TechEffectType.recoverWound) / ConstantConfig.base_percent_value);
        if (addWoundedRate > 0) {
            heroWoundToSurvivedRateMap.put(attackUserId, addWoundedRate);
            LoggerService.debug("user {} skillatk heroSso attack mapNode {} success, woundRate {}", attackUserId, mapNode.getId(), addWoundedRate);
            heroWoundToSurvivedUserIds.add(attackUserId);
        }
    }

    public void processSoldiersInBattle(SurvivalUserInfo userInfo, Map<Integer, Integer> allSoldiers, Map<Integer, Integer> survivedSoldiers, SurvivalMapNode mapNode,
            Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deadSoldiers, double powerRate, Set<Long> attackers, SurvivalBattle battle, Set<Long> sosUserIds,
            Map<Long, Double> heroWoundToSurvivedRateMap,Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
    	SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        double surviveRate = Math.max(0, (Math.pow(powerRate, 0.5) - 0.1) * 0.6);
        surviveRate = Math.max(surviveRate, 1 - constantConf.getLostRate() / ConstantConfig.base_percent_value);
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
        if(userInfo.getId() > 0) {
        	LoggerService.logSoldiers(userInfo.getId(), deadSoldiers, "dead_soldiers");
            processWoundedSoldiers(userInfo, woundedSoldiers, deadSoldiers);
        }
    }

    public void processWoundedSoldiers(SurvivalUserInfo userInfo, Map<Integer, Integer> woundedSoldiers, Map<Integer, Integer> deadSoldiers) {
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
        SurvivalArmyService.instance.addWoundedSoldiers(userInfo, woundedSoldiers);
        // todo 如果woundedToDead.size>0, 需要发邮件
    }

    // 战斗引擎算出来的杀兵数和战斗结果算出来的杀兵数是不一致的，一个是真实的杀兵，一个是要算拆损存活的，所以用一个比值重算一遍
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersInBattle(SurvivalBattle battle, Set<Long> attackers, Map<Long, Map<Integer, Integer>> survivedSoldierMap,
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
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersPopInBattle(SurvivalBattle battle, Set<Long> attackers,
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

    private BurningBuild damageMapNode(Map<Long, Map<Integer, Integer>> attackerSoldiers, SurvivalMapNode mapNode, BattleReport battleReport, long attackTotalPower) {
//        BurningBuild burningBuild = null;
//        if (mapNode.isCity()) {
//            SurvivalCityNode cityNode = (SurvivalCityNode) mapNode;
//            SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(cityNode.getUserId());
//            burningBuild = SurvivalCityNodeService.instance.damage(userInfo);
//        }
//        return burningBuild;
    	return null;
    }

    private BattleReport createBattleReport(SurvivalMapNode mapNode, SurvivalBattle battle) {
        List<BattleTroopData> joinedTroopDataList = battle.getFinalBattleData().joinedTroopDataList;
        BattleTroopData defendTroop = null;
        for (BattleTroopData troopData : joinedTroopDataList) {
        	LoggerService.debug("createBattleReport... troopData.userId:{},isEnemy:{} ",troopData.userId,SurvivalBattleService.instance.isEnemy(troopData.userId, mapNode));
            if (!SurvivalBattleService.instance.isEnemy(troopData.userId, mapNode)) {
                defendTroop = troopData;
                break;
            }
        }
        if (defendTroop == null) {
            return null;
        }
        BattleData battleData = SurvivalBattleService.instance.createInitBattleData(mapNode, battle);
        battleData.marchingTroops = joinedTroopDataList;
        battleData.retreatUsers = battle.getRetreatUsers();
        battleData.attacker = battle.getFirstAttackerId();
//        battleData.attackerLastPathX = battle.getFirstAttackerPosX();
//        battleData.attackerLastPathY = battle.getFirstAttackerPosY();
        battleData.attackerLastPathSWNodeId = battle.getFirstAttackerPosNodeId();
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
            if (userId < 0)
                continue;
            int killScore = 0;
            try {
                Map<Integer, Integer> allDeathSoldiers = Maps.newHashMap();
                float rate = KillScoreManager.calcSurvivalKillSoliderRate(userId, killSoliderMap, deathSoliderMap, woundedSoliderMap, attackers, defenders, 1.0f, allDeathSoldiers, false);
                for (Entry<Integer, Integer> ent : allDeathSoldiers.entrySet()) {
                    WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(ent.getKey());
                    if (conf != null && !GlobalType.isTitan(ent.getKey()) && !GlobalType.isFighter(ent.getKey())) {
                        killScore += WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey()) * ent.getValue() * SurvivalWarKillConfManager.getKillScore(conf.getLevel());
                    }
                }
                killScore = (int) (killScore * rate);
            } catch (Exception e) {
                LoggerService.error("SurvivalBattleResultService.recordKillScore error.", e);
            }
            map.put(userId, killScore);
        }
        return map;
    }

    public NpcBattleResult processActivityNpcResult(SurvivalBattle battle, SurvivalBattleResult battleResult, NpcConf conf) {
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

    protected Map<Integer, Double> getNpcLeftHp(SurvivalBattle battle) {
        Map<Integer, Double> retMap = new HashMap<Integer, Double>();
        BattleData battleData = battle.getFinalBattleData();
        for (BattleArmyData armyData : battleData.snapData.armies) {
            for (BattleWarriorData warriorData : armyData.warriors) {
                for (Entry<Long, Map<Integer, Double>> entry : warriorData.soldiers.entrySet()) {
                    long userId = entry.getKey();
                    if (userId < 0) {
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

    private Map<Long, Double> getNpcBattleUserDamageMap(SurvivalBattle battle) {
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
            if (userId < 0) {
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
