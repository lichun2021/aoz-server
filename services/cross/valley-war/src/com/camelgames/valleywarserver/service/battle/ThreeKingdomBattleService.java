package com.camelgames.valleywarserver.service.battle;

import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.EngineBattleType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKItemConf;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBattleReport;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomLuckyDice;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarUser;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.service.LoggerService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomCenterService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomMailService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomNodeManager;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomWarUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class ThreeKingdomBattleService {

    public static ThreeKingdomBattleService instance = new ThreeKingdomBattleService();

    public void prcessBattle(ThreeKingdomWarUser atkUser, ThreeKingdomWarNode node, ThreeKingdomBattleResult battleResult) {
        boolean isAttackerWin = battleResult.isAttackerWin;
        if (isAttackerWin) {
            atkUser.addSolider(battleResult.survivedSoldierMap.get(atkUser.getUserId()));
            if(node.getItemId() != GlobalType.tkMirrorItem.id()) {
            	atkUser.addKillSoliders(battleResult.deathSoliderMap.get(node.getDefUserId()));
            }
            node.setWinUserId(atkUser.getUserId());
            node.setWinAlliId(atkUser.getAllianceId());
            node.addKillSoliders(battleResult.deathSoliderMap.get(atkUser.getUserId()));
            
            ThreeKingdomLuckyDice dice = ThreeKingdomNodeManager.instance.findLuckyDiceByNode(node.getWarRealmId(), node.getDefAlliId(), node.getNodeId());
        	if(dice != null) {
        		dice.setDropUserId(atkUser.getUserId());
        		dice.setDropTime(Time.nowInt());
        		
        		ThreeKingdomCenterService.instance.updateDice(dice);
        	}
        } else {
            Map<Integer, Integer> survivedSoldierMap = battleResult.survivedSoldierMap.get(node.getDefUserId());
            Map<Integer, Integer> curMap = Maps.newConcurrentMap();
            for (int gid : survivedSoldierMap.keySet()) {
            	if(survivedSoldierMap.get(gid) > 0) {
            		curMap.put(gid, survivedSoldierMap.get(gid));
            	}else {
            		LoggerService.debug("ThreeKingdomBattleService prcessBattle gid :{} cur soldier is 0",gid);
            	}
                
            }

            node.setNewSoliders(curMap);
            node.addKillSoliders(battleResult.deathSoliderMap.get(atkUser.getUserId()));
            if(node.getItemId() != GlobalType.tkMirrorItem.id()) {
            	atkUser.addKillSoliders(battleResult.deathSoliderMap.get(node.getDefUserId()));
            }
        }
        node.setDefCount(node.getDefCount() + 1);
        ThreeKingdomWarUserManager.instance.update(atkUser);
        ThreeKingdomNodeManager.instance.updateWarNode(node);
    }

    public ThreeKingdomBattleResult fightBattle(int nodeId, long warId, ThreeKingdomWarUser atkUser, Map<Integer, Integer> atkSolider,
            ThreeKingdomWarNode node, Map<Integer, Integer> defSolider, Integer itemBuff, boolean allDeath,List<Integer> atkerTitanBattleInfo,
            List<Integer> atkerTitanSkinInfo, List<Integer> atkerFighterBattleInfo, List<Integer> atkInspire, List<Integer> defInspire,
            List<Integer> atkBreak, List<Integer> defBreak, Integer atkFighterAdvanceLevel, Integer atkFighterSkinGid) {

        long startTime = Time.nowLong();

        Battle battle = new Battle();
        battle.setId(node.getId() * 100000);
        battle.setStartTime(startTime);
        battle.setNodeId(node.getId());
        battle.setInitRandomSeed((int) (startTime % (30 * 24 * 3600)));
//        battle.setBattleSeed(BattleSeedGenerator.createRandomSeed());
        battle.setValleyFirstAttackerId(atkUser.getUserId());
        battle.setValleyFirstDefenderId(node.getDefUserId());
        

        battle.setCurrentBattleData(createInitBattleData(battle));

        BattleData battleData = battle.getCurrentBattleData();
        battleData.battleType = EngineBattleType.crossMine.id();
        int atkAdjust = ThreeKingdomCenterService.instance.getAllianceAdjust(warId, atkUser.getAllianceId(),atkUser.getUserId());
        BattleTroopData attackTroop = buildTroopDataAtk(atkUser, atkSolider, itemBuff,atkerTitanBattleInfo,atkerTitanSkinInfo, atkerFighterBattleInfo, atkInspire, atkBreak,atkAdjust, atkFighterAdvanceLevel, atkFighterSkinGid);
        battleData.marchingTroops.add(attackTroop);

        List<Integer> defenderTitanBattleInfo = node.getTitanBattleInfo();
        List<Integer> defenderTitanSkinInfo = node.getTitanSkinInfo();
        List<Integer> defenderFighterBattleInfo = node.getFighterBattleInfo();
        int defAdjust = ThreeKingdomCenterService.instance.getAllianceAdjust(warId, node.getDefAlliId(),node.getDefUserId());
        BattleTroopData defendTroop = buildTroopDataDef(node, defSolider, defenderTitanBattleInfo, defenderTitanSkinInfo, defenderFighterBattleInfo, defInspire, defBreak, defAdjust, node.getFighterAdvanceLevel(), node.getFighterSkinGid());
        battleData.marchingTroops.add(defendTroop);

        Set<Long> attackers = Sets.newHashSet();
        attackers.add(attackTroop.userId);
        Set<Long> defenders = Sets.newHashSet();
        defenders.add(defendTroop.userId);
        
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        
        battleData.setArmySourceId();

        boolean quickFight = false;
        battle.setQuickFight(quickFight);
        RPCBattleFight.Response response = BattleService.instance.fight(battleData, 0);
        battle.setFinalBattleData(response.finalBattleData);
        battle.setCurrentBattleData(response.battleData);

        // 剩余兵处理
        Map<Long, Map<Integer, Integer>> fallSoldierMap = computeFallSoldierMap(response.finalBattleData.scores);
        Map<Long, Map<Integer, Integer>> survivedSoldierMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> woundedSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> deathSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> killSoliderMap = Maps.newHashMap();
        Map<Long, Map<Integer, Integer>> killSoldierPopMap = Maps.newHashMap();

        boolean isAttackerWin = response.finalBattleData.attackerWin;

        Set<Long> heroWoundToSurvivedUserIds = Sets.newHashSet();
        Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap = Maps.newHashMap();//伤转活
        processTroopsInBattle(atkUser, attackers, atkSolider, node, defSolider,fallSoldierMap, survivedSoldierMap,woundedSoliderMap, deathSoliderMap, heroWoundToSurvivedUserIds, heroWoundToSurvivedMap);
        
        
        Map<Long, Integer> powerLoseMap = processPowerLose(woundedSoliderMap, deathSoliderMap);
        Map<Long, Integer> powerBeforeBattleMap = getUserTroopPowers(atkUser, atkSolider, node, defSolider);
        
        killSoliderMap = processKilledSoldiersInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap, deathSoliderMap);
        killSoldierPopMap = processKilledSoldiersPopInBattle(battle, attackers, survivedSoldierMap, woundedSoliderMap,
                deathSoliderMap);
        
        BattleReport battleReport = battle.isQuickFight() ? null : createBattleReport(battle);
        Set<Long> retreatUserIds = Sets.newHashSet();
        List<Long> userIds = Lists.newArrayList();
        userIds.add(attackTroop.userId);
        userIds.add(defendTroop.userId);
        ThreeKingdomBattleResult result = new ThreeKingdomBattleResult(battle, isAttackerWin, null, userIds, Sets.newHashSet(attackers), Sets.newHashSet(defenders), powerLoseMap, powerBeforeBattleMap,
                battleReport, survivedSoldierMap, woundedSoliderMap, deathSoliderMap, killSoliderMap,killSoldierPopMap,retreatUserIds);

        return result;
    	
    }

    public void processTroopsInBattle(ThreeKingdomWarUser atkUser, Set<Long> attackers, Map<Integer, Integer> attackSoliderMap, ThreeKingdomWarNode node, Map<Integer, Integer> defSoliderMap,Map<Long, Map<Integer, Integer>> fallSoldiers,
            Map<Long, Map<Integer, Integer>> allSurvivedSoldiers,Map<Long, Map<Integer, Integer>> allWoundedSolider, Map<Long, Map<Integer, Integer>> allDeadSolider, Set<Long> heroWoundToSurvivedUserIds, Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        Map<Long, Map<Integer, Integer>> allUserSoldiers = new LinkedHashMap<Long, Map<Integer, Integer>>();
        allUserSoldiers.put(atkUser.getUserId(), Maps.newHashMap(attackSoliderMap));
        allUserSoldiers.put(node.getDefUserId(), Maps.newHashMap(defSoliderMap));
        
        allSurvivedSoldiers.clear();
        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            long userId = entry.getKey();
            allSurvivedSoldiers.put(userId, GameUtility.dec(entry.getValue(), fallSoldiers.get(userId)));
        }

        for (Entry<Long, Map<Integer, Integer>> entry : allUserSoldiers.entrySet()) {
            long uid = entry.getKey();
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

            processSoldiersInBattle(uid, attackers, userSoldiers, survivedSoldiers, deadSoldiers);
        }
        allSurvivedSoldiers = Maps.newHashMap(allSurvivedSoldiers);
        
    }

    public void processSoldiersInBattle(long userId, Set<Long> attackers, Map<Integer, Integer> allSoldiers, Map<Integer, Integer> survivedSoldiers, Map<Integer, Integer> deadSoldiers) {
        double surviveRate = 0;
        double sceneWoundRate = 0;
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

            int totalWoundedCount = (int) (deadCount * (sceneWoundRate));
            deadCount -= totalWoundedCount;

            if (deadCount < 0) {
                throw RPCExceptions.unknow(String.format("gid %d total %d survived %d dead %d lostAdd %d  total wounded %d ", gid, totalCount, survivedCount, deadCount, surviveAdd,
                        totalWoundedCount));
            }
            if (deadCount + totalWoundedCount > 0) {
                deadSoldiers.put(gid, deadCount + totalWoundedCount);
            }
            if (survivedCount > 0) {
                survivedSoldiers.put(gid, survivedCount);
            }
        }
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

    private BattleData createInitBattleData(Battle battle) {
        BattleData battleData = new BattleData();
        battleData.snapData.timeNotCounted = 0;
        battleData.snapData.itemId = 0;
        battleData.snapData.frameCount = 0;
        battleData.snapData.startTime = battle.getStartTime();
        battleData.id = battle.getId();
        battleData.disableTech = false;
        battleData.noSideTech = false;
        return battleData;
    }
    
    private List<Integer> combineEffect(List<Integer> effects, Map<Integer, Integer> addEffects) {
        Map<Integer, Integer> mapEffects = GameUtility.convertIntListToMap(effects);
        for (Entry<Integer, Integer> entry : addEffects.entrySet()) {
            int gid = entry.getKey();
            int value = entry.getValue();
            if (gid == TechEffectType.battleAtt.id()) {
                for (TechEffectType type : TechEffectType.attTypes) {
                    add(mapEffects, type.id(), value);
                }
            } else if (gid == TechEffectType.battleDef.id()) {
                for (TechEffectType type : TechEffectType.defTypes) {
                    add(mapEffects, type.id(), value);
                }
            } else if (gid == TechEffectType.battleHp.id()) {
                for (TechEffectType type : TechEffectType.hpTypes) {
                    add(mapEffects, type.id(), value);
                } 
            } else if (gid == TechEffectType.TitanAllAttack.id()) {
                for (TechEffectType type : TechEffectType.titanAttTypes) {
                    add(mapEffects, type.id(), value);
                } 
            } else if (gid == TechEffectType.TitanAllDefend.id()) {
                for (TechEffectType type : TechEffectType.titanDefTypes) {
                    add(mapEffects, type.id(), value);
                } 
            } else if (gid == TechEffectType.TitanAllHp.id()) {
                for (TechEffectType type : TechEffectType.titanHpTypes) {
                    add(mapEffects, type.id(), value);
                } 
            } else {
                add(mapEffects, gid, value);
            }
        }
        return GameUtility.convertMapToIntList(mapEffects);
    }
    
    public void add(Map<Integer, Integer> map, Integer key1, Integer value2) {
        Integer value1 = map.get(key1);
        if (value1 == null) {
            value1 = 0;
        }
        value1 += value2;
        if (value1 > 0) {
            map.put(key1, value1);
        }
    }

    private BattleTroopData buildTroopDataAtk(ThreeKingdomWarUser atkUser, Map<Integer, Integer> atkSolider, Integer itemBuff,
        List<Integer> atkerTitanBattleInfo,List<Integer> atkerTitanSkinInfo, List<Integer> atkerFighterBattleInfo, List<Integer> inspire,
        List<Integer> destroy, int warAdjust, Integer atkFighterAdvanceLevel, Integer atkFighterSkinGid) {
    	ThreeKingdomUserInfo user = ThreeKingdomCenterService.instance.findUser(atkUser.getUserId());
    	ThreeKingdomAlliInfo alliance = ThreeKingdomCenterService.instance.findAlli(atkUser.getAllianceId());

        TroopFormation formation = new TroopFormation(atkUser.getUserId(), atkSolider);

        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = atkUser.getId();
        troopData.userId = user.getId();
        troopData.armyId = 1;
        troopData.armySourceId = atkUser.getAllianceId();
        troopData.arriveTime = 0L;
        troopData.arriveFrame = 0;
        troopData.userView = new ViewUserSimple();
        troopData.userView.id = user.getId();
        troopData.userView.id = user.getId();
        troopData.userView.icon = user.getSystemIcon();
        troopData.userView.customIcon = user.getCustomIcon();
        troopData.userView.level = 0;
        troopData.userView.name = user.getName();
        troopData.userView.allianceShortName = alliance.getShortName();
        troopData.userView.allianceFullName = alliance.getName();
        troopData.userView.armySourceId = atkUser.getAllianceId();
        troopData.userView.power = WarriorConfManager.getInstance().getWarriorPower(atkUser.getNewSoliders());
        troopData.userView.x = -1;
        troopData.userView.y = -1;
        troopData.userView.battleTechs = combineEffect(atkUser.getTechs(), TKGVGConfManager.getInstance().getEffect(inspire, destroy, 1));
        troopData.userView.titanBattleInfo = atkerTitanBattleInfo;
        troopData.userView.titanSkinInfo = atkerTitanSkinInfo;
        troopData.userView.fighterBattleInfo = atkerFighterBattleInfo;
        troopData.userView.fighterAdvanceLevel = atkFighterAdvanceLevel;
        troopData.userView.fighterSkinGid = atkFighterSkinGid;
        troopData.userView.stormItemCount = atkUser.getStormItemCount();
        if (itemBuff != null) {
            troopData.userView.battlePvpTkItemBuffs = new ArrayList<Integer>();
            troopData.userView.battlePvpTkItemBuffs.add(itemBuff);
        }
        if(warAdjust > 0) {
        	troopData.userView.battlePvpTkAlliAdjust = Lists.newArrayList();
        	troopData.userView.battlePvpTkAlliAdjust.add(GlobalType.tkWarAdjust.id());
        	troopData.userView.battlePvpTkAlliAdjust.add(warAdjust);
        }
        
        troopData.isAttack = true;
        BattleFieldPosition pos = BattleFieldPosition.bottom;
        formation.buildData(troopData, pos);
        return troopData;
    }

    private BattleTroopData buildTroopDataDef(ThreeKingdomWarNode node, Map<Integer, Integer> defSolider,List<Integer> defenderTitanBattleInfo,
        List<Integer> defenderTitanSkinInfo, List<Integer> defenderFighterBattleInfo, List<Integer> inspire, List<Integer> destroy, int defAdjust, Integer defFighterAdvanceLevel, Integer defFighterSkinGid) {
        ThreeKingdomUserInfo user = ThreeKingdomCenterService.instance.findUser(node.getDefUserId());
        ThreeKingdomAlliInfo alliance = ThreeKingdomCenterService.instance.findAlli(node.getDefAlliId());

        TroopFormation formation = new TroopFormation(node.getDefUserId(), defSolider);

        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = node.getId();
        troopData.userId = user.getId();
        troopData.armyId = 2;
        troopData.armySourceId = node.getDefAlliId();
        troopData.arriveTime = 0L;
        troopData.arriveFrame = 0;
        troopData.userView = new ViewUserSimple();
        troopData.userView.id = user.getId();
        troopData.userView.id = user.getId();
        troopData.userView.icon = user.getSystemIcon();
        troopData.userView.customIcon = user.getCustomIcon();
        troopData.userView.level = 0;
        troopData.userView.name = user.getName();
        troopData.userView.allianceShortName = alliance.getShortName();
        troopData.userView.allianceFullName = alliance.getName();
        troopData.userView.armySourceId = node.getDefAlliId();
        troopData.userView.power = WarriorConfManager.getInstance().getWarriorPower(defSolider);
        troopData.userView.x = -1;
        troopData.userView.y = -1;
        troopData.userView.battleTechs = combineEffect(node.getTechs(), TKGVGConfManager.getInstance().getEffect(inspire, destroy, 2));
        List<Integer> tempBattleTechs = Lists.newArrayList();
        
        int inheritCount = node.getInheritCount();
        if(inheritCount > 0) {
        	tempBattleTechs.addAll(troopData.userView.battleTechs);
        	TKItemConf inheritConf = ConfigManager.getInstance().getTKItemConfMap().get(GlobalType.tkInheritItem.id());
        	List<Integer> inheritEffects = inheritConf.getEffect();
        	Map<Integer, Integer> finalInheritEffects = Maps.newHashMap();
        	for(int i = 0;i < inheritEffects.size() ;i +=2) {
        		finalInheritEffects.put(inheritEffects.get(i), inheritEffects.get(i+1) * inheritCount);
        	}
        	troopData.userView.battleTechs = combineEffect(tempBattleTechs,finalInheritEffects);
        }
        tempBattleTechs.clear();
        int focusItemCount = ThreeKingdomNodeManager.instance.getFocusItemCount(node.getWarRealmId(), node.getDefAlliId(), ThreeKingdomNodeManager.instance.getIslandId(node.getNodeId()));
        if(focusItemCount > 0) {
        	tempBattleTechs.addAll(troopData.userView.battleTechs);
        	TKItemConf focusConf = ConfigManager.getInstance().getTKItemConfMap().get(GlobalType.tkFocusItem.id());
        	List<Integer> focusEffects = focusConf.getEffect1();
        	Map<Integer, Integer> finalFocusEffects = Maps.newHashMap();
        	for(int i = 0;i < focusEffects.size() ;i +=2) {
        		finalFocusEffects.put(focusEffects.get(i), focusEffects.get(i+1) * focusItemCount);
        	}
        	troopData.userView.battleTechs = combineEffect(tempBattleTechs,finalFocusEffects);
        }
        
        troopData.userView.titanBattleInfo = defenderTitanBattleInfo;
        troopData.userView.titanSkinInfo = defenderTitanSkinInfo;
        troopData.userView.fighterBattleInfo = defenderFighterBattleInfo;
        troopData.userView.fighterAdvanceLevel = defFighterAdvanceLevel;
        troopData.userView.fighterSkinGid = defFighterSkinGid;
        if (node.getItemId() != 0) {
        	TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(node.getItemId());
            if (itemConf != null) {
                troopData.userView.battlePvpTkItemBuffs = new ArrayList<Integer>();
                troopData.userView.battlePvpTkItemBuffs.add(itemConf.getGid());
            }
        }
        
        if(defAdjust > 0) {
        	troopData.userView.battlePvpTkAlliAdjust = Lists.newArrayList();
        	troopData.userView.battlePvpTkAlliAdjust.add(GlobalType.tkWarAdjust.id());
        	troopData.userView.battlePvpTkAlliAdjust.add(defAdjust);
        }
        troopData.isAttack = false;
        BattleFieldPosition pos = BattleFieldPosition.top;
        formation.buildData(troopData, pos);
        return troopData;
    }

    private ThreeKingdomBattleReport createBattleReport(Battle battle) {
        List<BattleTroopData> joinedTroopDataList = battle.getFinalBattleData().joinedTroopDataList;
        BattleData battleData = createInitBattleData(battle);
        battleData.marchingTroops = joinedTroopDataList;
        battleData.retreatUsers = battle.getRetreatUsers();
        battleData.attacker = battle.getFirstAttackerId();
        battleData.defender = battle.getFirstDefenderId();
        battleData.battleType = EngineBattleType.crossMine.id();
        battleData.setArmySourceId();
        ThreeKingdomBattleReport battleReport = new ThreeKingdomBattleReport();
        battleReport.setNodeId(battle.getId());
        battleReport.setStartTime((int) (battle.getStartTime() / 1000));
        battleReport.setEndTime((int) (battle.getFinishTime() / 1000));

        try {
            battleReport.setData(MyMessagePack.getInstance().write(battleData));
        } catch (IOException e) {
            LoggerService.error("save battle data error " + battle.getId(), e);
            throw RPCExceptions.unknow(e);
        }
        ThreeKingdomCenterService.instance.getStorageManager().create(battleReport);
        LoggerService.debug("createBattleReport id:{}",battleReport.getId());
        return battleReport;
    }

    public PvpMail createPvpMail(int nodeId, boolean isQuickFight, long warId, boolean isAtkWin, List<Long> userIds, ThreeKingdomWarUser atkUser, ThreeKingdomWarNode node, Map<Long, Integer> powerLoseMap,
            BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoliderMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> deathSoliderMap,
            Map<Long, Map<Integer, Integer>> killSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderPopMap, ThreeKingdomBattleResult battleResult, Integer itemId,int mailScore, int defendItemId, 
            List<Integer> atkInspire, List<Integer> defInspire,int nodeScore) {
        Map<Long, PvpUser> attackerMap = Maps.newHashMap();
        Map<Long, PvpUser> defenderMap = Maps.newHashMap();
        int inheritCount = node.getInheritCount();
        int focusItemCount = ThreeKingdomNodeManager.instance.getFocusItemCount(node.getWarRealmId(), node.getDefAlliId(), ThreeKingdomNodeManager.instance.getIslandId(node.getNodeId()));
        PvpUser pvpAttUser = new PvpUser();
        pvpAttUser.setUserId(atkUser.getUserId());
        pvpAttUser.setPowerLose(powerLoseMap.get(atkUser.getUserId()) == null ? 0 : powerLoseMap.get(atkUser.getUserId()));

        // 设置战斗数据详细信息
        pvpAttUser.addSurvived(survivedSoliderMap.get(atkUser.getUserId()));
        pvpAttUser.addWounded(woundedSoliderMap.get(atkUser.getUserId()));
        pvpAttUser.addDeath(deathSoliderMap.get(atkUser.getUserId()));
        pvpAttUser.addKill(killSoliderMap.get(atkUser.getUserId()));
        pvpAttUser.addKillPop(killSoliderPopMap.get(atkUser.getUserId()));
        pvpAttUser.setDiceBuffGids(atkUser.getDiceBuffGids());
        List<Integer> battleTechs = combineEffect(atkUser.getTechs(), TKGVGConfManager.getInstance().getEffect(atkInspire,defInspire, 1));
        pvpAttUser.setTechs(combineEffect(battleTechs, atkUser.getDiceBuffEffects()));
        pvpAttUser.setTitanBattleInfo(this.getTitanBattleInfoFromBattleResult(battleResult, atkUser.getUserId()));
        pvpAttUser.setTitanSkinInfo(this.getTitanSkinInfoFromBattleResult(battleResult, atkUser.getUserId()));
        pvpAttUser.setFightBattleInfo(this.getFighterBattleInfoFromBattleResult(battleResult, atkUser.getUserId()));
        pvpAttUser.setServerId(atkUser.getServerId());
        pvpAttUser.setStormItemUseCount(atkUser.getStormItemCount());
        attackerMap.put(atkUser.getUserId(), pvpAttUser);

        pvpAttUser.setAllianceId(atkUser.getAllianceId());

        pvpAttUser.setFullData(1);

        ThreeKingdomUserInfo userInfo = ThreeKingdomCenterService.instance.findUser(pvpAttUser.getUserId());

        pvpAttUser.setUserName(userInfo.getName());
        pvpAttUser.setUserSysIcon(userInfo.getSystemIcon());
        pvpAttUser.setUserCusIcon(userInfo.getCustomIcon());
        pvpAttUser.setIconBox(userInfo.getIconBox());
        pvpAttUser.setLegendV3(atkUser.getWinCount());
        if (userInfo.hasAlliance()) {
            ThreeKingdomAlliInfo worldAlliance = ThreeKingdomCenterService.instance.findAlli(userInfo.getAllianceId());
            if (worldAlliance != null) {
                pvpAttUser.setAllianceFullName(worldAlliance.getName());
                pvpAttUser.setAllianceShortName(worldAlliance.getShortName());
                pvpAttUser.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
            }
        }

        if (itemId != null) {
            pvpAttUser.getBattleTkUseItem().add(itemId);
        }

        PvpUser pvpDefUser = new PvpUser();
        if (node.getDefUserId() != 0) {
            pvpDefUser.setUserId(node.getDefUserId());
            pvpDefUser.setPowerLose(powerLoseMap.get(node.getDefUserId()) == null ? 0 : powerLoseMap.get(node.getDefUserId()));

            // 设置战斗数据详细信息
            pvpDefUser.addSurvived(survivedSoliderMap.get(node.getDefUserId()));
            pvpDefUser.addWounded(woundedSoliderMap.get(node.getDefUserId()));
            pvpDefUser.addDeath(deathSoliderMap.get(node.getDefUserId()));
            pvpDefUser.addKill(killSoliderMap.get(node.getDefUserId()));
            pvpDefUser.addKillPop(killSoliderPopMap.get(node.getDefUserId()));
            pvpDefUser.setTechs(combineEffect(node.getTechs(), TKGVGConfManager.getInstance().getEffect(defInspire,defInspire, 2)));
            pvpDefUser.setTitanBattleInfo(this.getTitanBattleInfoFromBattleResult(battleResult, node.getDefUserId()));
            pvpDefUser.setTitanSkinInfo(this.getTitanSkinInfoFromBattleResult(battleResult, node.getDefUserId()));
            pvpDefUser.setFightBattleInfo(this.getFighterBattleInfoFromBattleResult(battleResult, node.getDefUserId()));

            ThreeKingdomUserInfo defInfo = ThreeKingdomCenterService.instance.findUser(pvpDefUser.getUserId());

            pvpDefUser.setServerId(defInfo.getServerId());
            defenderMap.put(pvpDefUser.getUserId(), pvpDefUser);

            pvpDefUser.setAllianceId(defInfo.getAllianceId());

            pvpDefUser.setFullData(1);

            pvpDefUser.setUserName(defInfo.getName());
            pvpDefUser.setUserSysIcon(defInfo.getSystemIcon());
            pvpDefUser.setUserCusIcon(defInfo.getCustomIcon());
            pvpDefUser.setIconBox(defInfo.getIconBox());
            if (defInfo.hasAlliance()) {
                ThreeKingdomAlliInfo worldAlliance = ThreeKingdomCenterService.instance.findAlli(defInfo.getAllianceId());
                if (worldAlliance != null) {
                    pvpDefUser.setAllianceFullName(worldAlliance.getName());
                    pvpDefUser.setAllianceShortName(worldAlliance.getShortName());
                    pvpDefUser.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
                }
            }
            if (defendItemId != 0) {
                pvpDefUser.getBattleTkUseItem().add(defendItemId);
            }
            pvpDefUser.setInheritCount(inheritCount);
            pvpDefUser.setFocusCount(focusItemCount);
        }
        
        PvpMail pvpMail = ThreeKingdomMailService.instance.sendPvpMail(userIds, nodeId, warId, isQuickFight, isAtkWin, battleReport, attackerMap, defenderMap,mailScore,nodeScore);
        
        return pvpMail;
    }

    public List<Integer> getTitanBattleInfoFromBattleResult(ThreeKingdomBattleResult result, long userId) {
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();
            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanBattleInfo);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanBattleInfo);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanBattleInfo);
                }
            }
        }
        return new ArrayList<>();
    }

    public List<Integer> getTitanSkinInfoFromBattleResult(ThreeKingdomBattleResult result, long userId) {
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();
            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanSkinInfo);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanSkinInfo);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.titanSkinInfo);
                }
            }
        }
        return new ArrayList<>();
    }

    public List<Integer> getFighterBattleInfoFromBattleResult(ThreeKingdomBattleResult result, long userId) {
        if (result.battle != null && result.battle.getFinalBattleData() != null) {
            BattleData data = result.battle.getFinalBattleData();
            for (BattleTroopData t : data.marchingTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.fighterBattleInfo);
                }
            }
            for (BattleTroopData t : data.enteringTroops) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.fighterBattleInfo);
                }
            }
            for (BattleTroopData t : data.joinedTroopDataList) {
                if (t.userView != null && t.userView.id == userId) {
                    return Lists.newArrayList(t.userView.fighterBattleInfo);
                }
            }
        }
        return new ArrayList<>();
    }

    public Map<Long, Integer> getUserTroopPowers(ThreeKingdomWarUser atkUser, Map<Integer, Integer> atkSolider, ThreeKingdomWarNode node, Map<Integer, Integer> defSolider) {
        Map<Long, Integer> powers = Maps.newHashMap();
        int power = 0;
        power = WarriorConfManager.getInstance().getWarriorPower(atkSolider);
        powers.put(atkUser.getUserId(), power);
        power = WarriorConfManager.getInstance().getWarriorPower(defSolider);
        powers.put(node.getDefUserId(), power);
        return powers;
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

    public List<Integer> getBattleTechsFromBattleResult(ValleyBattleResult result, long userId, List<Integer> techs) {
        Map<Integer, Integer> battleTechMaps = Maps.newHashMap();
        battleTechMaps = GameUtility.add(battleTechMaps, GameUtility.convertIntListToMap(techs));
        return GameUtility.convertMapToIntList(battleTechMaps);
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
    
 // 战斗引擎算出来的杀兵数和战斗结果算出来的杀兵数是不一致的，一个是真实的杀兵，一个是要算拆损存活的，所以用一个比值重算一遍
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersInBattle(Battle battle, Set<Long> attackers, Map<Long, Map<Integer, Integer>> survivedSoldierMap,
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
    
    // 战斗引擎算出来的杀兵数和战斗结果算出来的杀兵数是不一致的，一个是真实的杀兵，一个是要算拆损存活的，所以用一个比值重算一遍
    private Map<Long, Map<Integer, Integer>> processKilledSoldiersPopInBattle(Battle battle, Set<Long> attackers,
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
    
}
