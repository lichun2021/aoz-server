package com.camelgames.valleywarserver.schedule;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.valleywar.GvgItemConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarAttack;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarInspire;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUser;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUserActScore;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.valleywarserver.service.LoggerService;
import com.camelgames.valleywarserver.service.ValleyBattleService;
import com.camelgames.valleywarserver.service.ValleyWarManager;
import com.camelgames.valleywarserver.service.ValleyWarNodeManager;
import com.camelgames.valleywarserver.service.ValleyWarService;
import com.camelgames.valleywarserver.service.ValleyWarUserManager;
import com.camelgames.valleywarserver.service.battle.ValleyBattleResult;
import com.camelgames.valleywarserver.world.WorldMessage;
import com.camelgames.valleywarserver.world.WorldMessageManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

public class ValleyWarFightEvent extends ScheduleEvent {

    private RPCValleyWarAttack.Request request;

    public ValleyWarFightEvent(RPCValleyWarAttack.Request request) {
        super(0);
        this.request = request;
    }

    @Override
    public void exec() {
        long userId = request.userId;
        long alliId = request.viewAlli.id;
        long warId = request.warId;
        int nodeId = request.nodeId;
        
        List<Integer> atkerTitanBattleInfo = request.titanBattleInfo;
        List<Integer> atkerTitanSkinInfo = request.titanSkinInfo;
        ValleyWarUser user = ValleyWarUserManager.instance.findUser(userId, warId);
        List<Integer> atkerFighterBattleInfo = user.getFighterBattleInfo();
        int fighterAdvanceLevel = user.getFighterAdvanceLevel();
        int fighterSkinGid = user.getFighterSkinGid();

        ValleyWar war = ValleyWarManager.instance.findWar(warId);

        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war %d is null", userId, warId);
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorDataError, "user %d war %d not in fight", userId, warId);
        Assertion.isTrue(war.getAttAllianceId() == alliId, RPCErrorType.ErrorDataError, "user %d war %d not in atk alli %d", userId, warId, alliId);

        ValleyWarNode defUser = ValleyWarNodeManager.instance.findNode(war.getId(), nodeId);
        Assertion.isTrue(defUser.getWinUserId() == 0, RPCErrorType.ErrorDataError, "user %d war %d have been attacked node %d", userId, warId, nodeId);
        RPCValleyWarAttack.Response resp = new RPCValleyWarAttack.Response();
        
        ValleyWarUser atkUser = ValleyWarUserManager.instance.findUser(userId, warId);
        List<Integer> soldiers = Lists.newArrayList();
        boolean feint = false;//佯攻
        if(request.itemId != null && request.itemId == GlobalType.valleyWarPvpItem2.id()) {
        	feint = true;
        }
        
        if(feint) {
        	Assertion.isTrue(atkUser.isArmyFull(), RPCErrorType.ErrorDataError, "user %d war %d cant use feint",userId, warId);
        	Map<Integer, Integer> halfMap = Maps.newHashMap();
        	for(Entry<Integer, Integer> entry : atkUser.getOldSoliders().entrySet()) {
        		if(GlobalType.isTitan(entry.getKey()) || GlobalType.isFighter(entry.getKey())) {
        			halfMap.put(entry.getKey(), 1);
        		}else {
        			int halfValue = entry.getValue() / 2;
            		if(halfValue == 0) {
            			continue;
            		}
            		halfMap.put(entry.getKey(), halfValue);
				}
        	}
        	soldiers = GameUtility.convertMapToIntList(halfMap);
        }else {
        	soldiers = GameUtility.convertMapToIntList(atkUser.getNewSoliders());
		}
        atkUser.setAttNodeId(nodeId);

        ValleyBattleResult battleResult = new ValleyBattleResult();
        boolean allDeath = false;
        Integer itemBuff = null;
        if (request.itemId != null) {
        	GvgItemConf itemConf = ConfigManager.getInstance().getGvgItemConfMap().get(request.itemId);
            if (itemConf != null && request.itemId != GlobalType.valleyWarPvpItem2.id()) {
            	itemBuff = itemConf.getGid();
            }
            if (request.itemId == GlobalType.valleyWarPvpItem1.id()) { // 兴奋剂
                allDeath = true;
            }
        }
        ValleyWarInspire atkInspire = ValleyWarService.instance.findValleyWarInspire(war.getActId(), atkUser.getAllianceId());
        ValleyWarInspire defInspire = null;
        List<Integer> defendLeftSoliders = Lists.newArrayList();
        
        if (defUser.getWinAlliId() == AllianceInfo.NO_ALLIANCE && defUser.getUserId() != 0) {
            Map<Integer, Integer> atkSolider = GameUtility.convertIntListToMap(soldiers);
            Assertion.isTrue(atkUser.hasEnoughSolider(atkSolider), RPCErrorType.ErrorDataError, "user %d solider not enough", userId);
            atkUser.removeSolider(atkSolider);
            ValleyWarUserManager.instance.update(atkUser);

            Map<Integer, Integer> defSolider = Maps.newHashMap(defUser.getNewSoliders());
            Map<Integer, Integer> curSolider = Maps.newConcurrentMap();
            for (int gid : defSolider.keySet()) {
                if (GlobalType.isPet(gid)) {
                    continue;
                }
                curSolider.put(gid, defSolider.get(gid));
            }
            defUser.removeSolider(curSolider);
            ValleyWarNodeManager.instance.update(defUser);
            LoggerService.debug("valleyWarAttack :" + atkUser.toString());
            LoggerService.debug("valleyWarAttack :" + atkSolider.toString());
            LoggerService.debug("valleyWarAttack :" + defUser.toString());
            LoggerService.debug("valleyWarAttack :" + curSolider.toString());
            
            defInspire = ValleyWarService.instance.findValleyWarInspire(war.getActId(), defUser.getAlliId());
            battleResult = ValleyBattleService.instance.fightBattle(nodeId, warId, atkUser, atkSolider, defUser, curSolider, itemBuff, allDeath,atkerTitanBattleInfo,atkerTitanSkinInfo, atkerFighterBattleInfo,
                    atkInspire != null ? atkInspire.getActive() : Lists.newArrayList(), defInspire != null ? defInspire.getActive() : Lists.newArrayList(), fighterAdvanceLevel, fighterSkinGid);
            ValleyBattleService.instance.prcessBattle(atkUser, defUser, battleResult);

            resp.killSoldiersCount = WarriorConfManager.getInstance().getWarriorPopulation(battleResult.deathSoliderMap.get(defUser.getUserId()));

            resp.lostSoldiers = WarriorConfManager.getInstance().getWarriorPopulation(battleResult.deathSoliderMap.get(atkUser.getUserId()));
            resp.isAttackerWin = battleResult.isAttackerWin;
            resp.killSoldiers = GameUtility.convertMapToIntList(battleResult.killSoliderMap.get(atkUser.getUserId()));
            defendLeftSoliders = GameUtility.convertMapToIntList(defUser.getNewSoliders());
            resp.nodePower = defUser.getPower();
            LoggerService.debug("ValleyWarFightEvent nodePower:{}",resp.nodePower);
        } else {
            defUser.setWinAlliId(atkUser.getAllianceId());
            defUser.setWinUserId(atkUser.getUserId());
            defUser.setDefCount(defUser.getDefCount() + 1);

            ValleyWarUserManager.instance.update(atkUser);

            resp.killSoldiersCount = 0;
            resp.lostSoldiers = 0;
            resp.isAttackerWin = true;
            resp.nodePower = 0;

            battleResult.userIds.add(atkUser.getUserId());
            battleResult.survivedSoldierMap.put(atkUser.getUserId(), GameUtility.convertIntListToMap(soldiers));
            LoggerService.debug("ValleyWarFightEvent nodePower:{}",resp.nodePower);
        }
        List<Long> atkMemberList = war.getAtkMemberList();
        if(!atkMemberList.contains(userId)) {
        	atkMemberList.add(userId);
        	war.setAtkMemberList(atkMemberList);
        	war.setAtkMemberCount(war.getAtkMemberCount() + 1);
        }
        ValleyWarManager.instance.refreshScore(war);
        
        if(allDeath) {
        	atkUser.setNewSoliders(Maps.newHashMap());
        }
        resp.allSoldiers = GameUtility.convertMapToIntList(atkUser.getOldSoliders());
        resp.curSoldiers = GameUtility.convertMapToIntList(atkUser.getNewSoliders());
        resp.nodeSoldiers = defendLeftSoliders;
        if(atkUser.getNewSoliders() != null) {
        	resp.currentPower = atkUser.getPower();
        }

        resp.userId = userId;
        resp.nodeId = nodeId;
        resp.warScore = war.getAtkScore();
        resp.nodeScore = defUser.getScore();
        resp.success = true;
        resp.warId = request.warId;
        resp.innerReq = request;
        resp.reportId = battleResult.battleReport != null ? battleResult.battleReport.getId() : 0;
        resp.sid = request.commonRequest.sid;
        
        int attackerLostPower = 0;
        int defenderLostPower = 0;
        if(battleResult.deathSoliderMap != null) {
        	if(battleResult.deathSoliderMap.get(atkUser.getUserId()) != null) {
        		attackerLostPower = WarriorConfManager.getInstance().getWarriorPower(battleResult.deathSoliderMap.get(atkUser.getUserId()));
        	}
        	if(defUser.getUserId() != 0 && battleResult.deathSoliderMap.get(defUser.getUserId()) != null) {
        		defenderLostPower = WarriorConfManager.getInstance().getWarriorPower(battleResult.deathSoliderMap.get(defUser.getUserId()));
        	}
        }

        int attackerOldPower =  WarriorConfManager.getInstance().getWarriorPower(atkUser.getOldSoliders());
        LoggerService.debug("attackerOldPower user :{},soliders:{},power:{}",atkUser.getUserId(),atkUser.getOldSoliders(),attackerOldPower);
        
        int killScore = ValleyWarService.instance.calKillSoliderPoints(atkUser.getUserId(),resp.warId,war.getActId(),battleResult.deathSoliderMap,defUser.getUserId());
        resp.killSoliderScore = killScore;
        int mailScore = killScore ; 
        
        if(request.itemId != null) {
        	GvgItemConf itemConf = ConfigManager.getInstance().getGvgItemConfMap().get(request.itemId);
            if (itemConf != null) {
            	resp.itemScore = itemConf.getPoints();
            	ValleyWarUserActScore userActScore = ValleyWarService.instance.findOrCreateValleyWarUserActScore(war.getActId(), atkUser.getUserId(), atkUser.getServerId());
            	userActScore.addScore(itemConf.getPoints());
            	ValleyWarService.instance.updateValleyWarUserActScore(userActScore);
            	mailScore += itemConf.getPoints();
            }
        }

        int defenderItemId = 0;
        if(defUser.getItemId() != 0) {
        	defenderItemId = defUser.getItemId();
        	GvgItemConf itemConf = ConfigManager.getInstance().getGvgItemConfMap().get(defUser.getItemId());
        	int effectType = itemConf.getEffectType();
        	if(effectType == 1 || resp.isAttackerWin) {
        		defUser.setItemId(0);
        		resp.breakItemScore = itemConf.getPoints();
        		ValleyWarUserActScore userActScore = ValleyWarService.instance.findOrCreateValleyWarUserActScore(war.getActId(), atkUser.getUserId(), atkUser.getServerId());
            	userActScore.addScore(itemConf.getPoints());
            	ValleyWarService.instance.updateValleyWarUserActScore(userActScore);
        		mailScore += itemConf.getPoints();
        	}
        }
        
        resp.defenceBuffId = defUser.getItemId();
        WorldMessage message = new WorldMessage(atkUser.getServerId(), resp);
        WorldMessageManager.instance.send(message);
        
        if(resp.isAttackerWin) {
        	atkUser.setWinCount(atkUser.getWinCount() + 1);
        }else {
        	atkUser.setWinCount(0);
		}
        
        PvpMail pvpMail = ValleyBattleService.instance.createPvpMail(nodeId, false, warId, resp.isAttackerWin, battleResult.userIds, atkUser, defUser, battleResult.powerLoseMap, battleResult.battleReport,
                battleResult.survivedSoldierMap, battleResult.woundedSoliderMap, battleResult.deathSoliderMap, battleResult.killSoliderMap, battleResult.killSoldierPopMap, battleResult,
                request.itemId,mailScore,defenderItemId,atkInspire != null ? atkInspire.getActive() : Lists.newArrayList(), defInspire != null ? defInspire.getActive() : Lists.newArrayList(),resp.nodeScore);
        
        ValleyWarService.instance.valleyBattleLog(resp, defUser,attackerLostPower,defenderLostPower,attackerOldPower,allDeath,pvpMail,atkUser.getWinCount());
        
        ValleyWarNodeManager.instance.update(defUser);
        ValleyWarUserManager.instance.update(atkUser);
    }
    

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }

}
