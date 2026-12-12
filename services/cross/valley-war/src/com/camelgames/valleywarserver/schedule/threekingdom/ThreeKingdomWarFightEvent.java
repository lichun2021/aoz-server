package com.camelgames.valleywarserver.schedule.threekingdom;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKItemConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKWarAttack;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBaseDestroyLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBattleLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomInspire;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomLuckyDice;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserActScore;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWar;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarUser;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKLuckyDice;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKWarFormation;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.schedule.ScheduleEvent;
import com.camelgames.valleywarserver.service.LoggerService;
import com.camelgames.valleywarserver.service.battle.ThreeKingdomBattleResult;
import com.camelgames.valleywarserver.service.battle.ThreeKingdomBattleService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomActCenterManager;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomCenterService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomNodeManager;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomWarCenterManager;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomWarUserManager;
import com.camelgames.valleywarserver.world.WorldMessage;
import com.camelgames.valleywarserver.world.WorldMessageManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;

public class ThreeKingdomWarFightEvent extends ScheduleEvent {

    private RPCTKWarAttack.Request request;

    public ThreeKingdomWarFightEvent(RPCTKWarAttack.Request request) {
        super(0);
        this.request = request;
    }

    @Override
    public void exec() {
        long userId = request.userId;
        long alliId = request.viewAlli.id;
        long warId = request.warId;
        int nodeId = request.nodeId;
        long defendAllianceId = request.defendAllianceId;
        long attackAllianceId = request.alliId;
        
        List<Integer> atkerTitanBattleInfo = request.titanBattleInfo;
        List<Integer> atkerTitanSkinInfo = request.titanSkinInfo;
        ThreeKingdomWarUser user = ThreeKingdomWarUserManager.instance.findUser(userId, warId);
        List<Integer> atkerFighterBattleInfo = user.getFighterBattleInfo();
        int fighterAdvanceLevel = user.getFighterAdvanceLevel();
        int fighterSkinGid = user.getFighterSkinGid();

        ThreeKingdomWar war = ThreeKingdomWarCenterManager.instance.findWar(warId);
        ThreeKingdomActivityConf activityConf = ThreeKingdomCenterService.instance.getConf(war.getActId());
        List<ThreeKingdomWarRealm> warRealms = ThreeKingdomCenterService.instance.findWarRealmsByWarId(warId);
    	ThreeKingdomWarRealm warRealm = null;
    	for(ThreeKingdomWarRealm realm : warRealms) {
    		if(realm.getAttAllianceId() == alliId) {
    			warRealm = realm;
    		}
    	}
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war %d is null", userId, warId);
        Assertion.notNull(activityConf, RPCErrorType.ErrorDataError, "user %d activityConf %d is null", userId, warId);
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorDataError, "user %d war %d not in fight", userId, warId);

        ThreeKingdomWarNode node = ThreeKingdomNodeManager.instance.findNodeById(warRealm.getId(), defendAllianceId, nodeId);
        Assertion.isTrue(node.getWinUserId() == 0, RPCErrorType.ErrorDataError, "user %d war %d have been attacked node %d", userId, warId, nodeId);
        RPCTKWarAttack.Response resp = new RPCTKWarAttack.Response();
        
        ThreeKingdomWarUser atkUser = ThreeKingdomWarUserManager.instance.findUser(userId, warId);
        List<Integer> soldiers = Lists.newArrayList();
        boolean feint = false;//佯攻
        if(request.itemId != null && request.itemId == GlobalType.tkFeintItem.id()) {
        	feint = true;
        }
        
        if(feint) {
        	TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(GlobalType.tkFeintItem.id());
        	float canSendPer = itemConf.getEffect().get(1)*0.001f;
        	float realSendPer = itemConf.getEffect().get(0)*0.001f;
        	int totalPop = WarriorConfManager.getInstance().getWarriorPopulation(atkUser.getOldSoliders());
        	int curPop = WarriorConfManager.getInstance().getWarriorPopulation(atkUser.getNewSoliders());
        	Assertion.isTrue(curPop >=  (int)(totalPop * canSendPer), RPCErrorType.ErrorTKNodeBeenAttacked, "user %d war %d cant use feint",userId, warId);
        	Map<Integer, Integer> halfMap = Maps.newHashMap();
        	for(Entry<Integer, Integer> entry : atkUser.getNewSoliders().entrySet()) {
        		if(GlobalType.isTitan(entry.getKey()) || GlobalType.isFighter(entry.getKey())) {
        			halfMap.put(entry.getKey(), 1);
        		}else {
        			int halfValue = (int)(entry.getValue() * realSendPer);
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
        atkUser.setOperateNodeId(defendAllianceId *1000 + nodeId);

        ThreeKingdomBattleResult battleResult = new ThreeKingdomBattleResult();
        ThreeKingdomInspire atkInspire = ThreeKingdomCenterService.instance.findTKInspire(war.getActId(), alliId);
        ThreeKingdomInspire defInspire = null;
        List<Integer> defendLeftSoliders = Lists.newArrayList();
        
        Integer itemBuff = null;
        if (request.itemId != null) {
        	TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(request.itemId);
            if (itemConf != null) {
            	itemBuff = itemConf.getGid();
            }
        }
        
        Map<Integer, Integer> atkSolider = GameUtility.convertIntListToMap(soldiers);
        Assertion.isTrue(atkUser.hasEnoughSolider(atkSolider), RPCErrorType.ErrorDataError, "user %d solider not enough", userId);
        atkUser.removeSolider(atkSolider);
        ThreeKingdomWarUserManager.instance.update(atkUser);

        Map<Integer, Integer> defSolider = Maps.newHashMap(node.getNewSoliders());
        Map<Integer, Integer> curSolider = Maps.newConcurrentMap();
        for (int gid : defSolider.keySet()) {
            curSolider.put(gid, defSolider.get(gid));
        }
        node.removeSolider(curSolider);
        ThreeKingdomNodeManager.instance.updateWarNode(node);
        LoggerService.debug("TKWarAttack :" + atkUser.toString());
        LoggerService.debug("TKWarAttack :" + atkSolider.toString());
        LoggerService.debug("TKWarAttack :" + node.toString());
        LoggerService.debug("TKWarAttack :" + curSolider.toString());
        
        int mailScore = 0;
        if(request.itemId != null) {
        	TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(request.itemId);
            if (itemConf != null) {
            	resp.itemScore = itemConf.getPoints();
            	ThreeKingdomUserActScore userActScore = ThreeKingdomCenterService.instance.findThreeKingdomUserActScore(war.getActId(), userId);
            	userActScore.addScore(itemConf.getPoints());
            	ThreeKingdomCenterService.instance.update(userActScore);
            	mailScore += itemConf.getPoints();
            }
            
            if(request.itemId == GlobalType.tkStormItem.id()) {
            	atkUser.setStormItemCount(atkUser.getStormItemCount() + 1);
            }
        }
        
        defInspire = ThreeKingdomCenterService.instance.findTKInspire(war.getActId(), node.getDefAlliId());
        battleResult = ThreeKingdomBattleService.instance.fightBattle(nodeId, warId, atkUser, atkSolider, node, curSolider, itemBuff, false,atkerTitanBattleInfo,atkerTitanSkinInfo, atkerFighterBattleInfo,
        		atkInspire != null ? atkInspire.getBuffActive() : Lists.newArrayList(), defInspire != null ? defInspire.getBuffActive() : Lists.newArrayList(),
        		atkInspire != null ? atkInspire.getDebuffActive() : Lists.newArrayList(), defInspire != null ? defInspire.getDebuffActive() : Lists.newArrayList(), fighterAdvanceLevel, fighterSkinGid);
        ThreeKingdomBattleService.instance.prcessBattle(atkUser, node, battleResult);
        // 防守方 伤兵数
        resp.killSoldiersCount = WarriorConfManager.getInstance().getWarriorPopulation(battleResult.deathSoliderMap.get(node.getDefUserId()));
        // 进攻方 伤兵数
        resp.lostSoldiers = WarriorConfManager.getInstance().getWarriorPopulation(battleResult.deathSoliderMap.get(atkUser.getUserId()));
        resp.isAttackerWin = battleResult.isAttackerWin;
        // 进攻方 消灭的士兵
        resp.killSoldiers = GameUtility.convertMapToIntList(battleResult.killSoliderMap.get(atkUser.getUserId()));
        // 防守方 剩余的士兵
        defendLeftSoliders = GameUtility.convertMapToIntList(node.getNewSoliders());
        // 防守方使用的道具 可能是镜像部队、地雷
        int defendItemId = node.getItemId();
        int nodeScore = activityConf.getPoint();
        int extraScore = activityConf.getExtraPoint();
        int baseDestroyScore = activityConf.getCenterBreakPoint();
        
        int islandId = ThreeKingdomNodeManager.instance.getIslandId(nodeId);
        if(islandId == 0 && resp.isAttackerWin) {
            // 进攻的是主岛并获胜
        	ThreeKingdomWarCenterManager.instance.refreshAllRealmScore(warRealm, nodeScore, extraScore, baseDestroyScore);
        }else {
            // 进攻的是其他岛屿
        	ThreeKingdomWarCenterManager.instance.refreshScore(warRealm,alliId,nodeScore,extraScore,baseDestroyScore);
		}
        
        List<Long> atkMemberList = warRealm.getAtkMemberList();
        if(!atkMemberList.contains(userId)) {
        	atkMemberList.add(userId);
        	warRealm.setAtkMemberList(atkMemberList);
        	warRealm.setAtkMemberCount(warRealm.getAtkMemberCount() + 1);
        	LoggerService.debug("ThreeKingdomWarFightEvent warRealm:{},count:{},members:{}",warRealm.getId(),warRealm.getAtkMemberCount(),warRealm.getAtkMemberList());
        	ThreeKingdomCenterService.instance.update(warRealm);
        	LoggerService.debug("ThreeKingdomWarFightEvent after warRealm:{},count:{},members:{}",warRealm.getId(),warRealm.getAtkMemberCount(),warRealm.getAtkMemberList());
        }
        
        resp.allSoldiers = GameUtility.convertMapToIntList(atkUser.getOldSoliders());
        resp.curSoldiers = GameUtility.convertMapToIntList(atkUser.getNewSoliders());
        Map<Integer, Integer> spyMap = ThreeKingdomCenterService.instance.findSpyInfo(warRealm.getId(), defendAllianceId);
        boolean spied = spyMap.containsKey(nodeId);
        if(spied) {
        	resp.nodeSoldiers = defendLeftSoliders;
        }else {
        	resp.nodeSoldiers = null;
        }
        
        if(atkUser.getNewSoliders() != null) {
        	resp.currentPower = WarriorConfManager.getInstance().getWarriorPower(atkUser.getNewSoliders());
        }

        resp.userId = userId;
        resp.nodeId = nodeId;
        resp.warScore = warRealm.getAtkScore();
        resp.nodeScore = activityConf.getPoint();
        resp.success = true;
        resp.warId = request.warId;
        resp.innerReq = request;
        resp.reportId = battleResult.battleReport != null ? battleResult.battleReport.getId() : 0;
        
        resp.sid = request.commonRequest.sid;
        resp.defendItemId = defendItemId;
        resp.power = atkUser.getPower();
        resp.operateNodeId = atkUser.getOperateNodeId();
        if(resp.isAttackerWin) {
        	ThreeKingdomLuckyDice luckyDice = ThreeKingdomNodeManager.instance.findLuckyDiceByNode(warRealm.getId(), defendAllianceId, nodeId);
        	if(luckyDice != null) {
        		ViewTKLuckyDice viewTKLuckyDice = luckyDice.toView();
        		resp.luckyDice = viewTKLuckyDice;
        	}
        }
        
//        int defPower = WarriorConfManager.getInstance().getWarriorPowerWithoutTitanAndFighter(node.getNewSoliders());
//        if (node.getTitanPowerList().size() > 0) {
//            for (int m = 0; m < node.getTitanPowerList().size(); m += 2) {
//                if (node.getNewSoliders().containsKey(node.getTitanPowerList().get(m))) {
//                	defPower += node.getTitanPowerList().get(m + 1);
//                }
//            }
//        }
        int defPower = node.getPower();
        
        resp.nodePower = defPower;
        
        int attackerLostPower = 0;
        int defenderLostPower = 0;
        if(battleResult.deathSoliderMap != null) {
        	if(battleResult.deathSoliderMap.get(atkUser.getUserId()) != null) {
        		attackerLostPower = WarriorConfManager.getInstance().getWarriorPower(battleResult.deathSoliderMap.get(atkUser.getUserId()));
        	}
        	if(node.getDefUserId() != 0 && battleResult.deathSoliderMap.get(node.getDefUserId()) != null) {
        		defenderLostPower = WarriorConfManager.getInstance().getWarriorPower(battleResult.deathSoliderMap.get(node.getDefUserId()));
        	}
        }

        int attackerOldPower =  WarriorConfManager.getInstance().getWarriorPower(atkUser.getOldSoliders());
        LoggerService.debug("attackerOldPower user :{},soliders:{},power:{}",atkUser.getUserId(),atkUser.getOldSoliders(),attackerOldPower);
        
        int killScore = ThreeKingdomCenterService.instance.calKillSoliderPoints(atkUser.getUserId(),resp.warId,war.getActId(),battleResult.deathSoliderMap,node.getDefUserId());
        resp.killSoliderScore = killScore;
        mailScore += killScore ; 
        
        //处理传承之力道具
        if(node.getItemId() == GlobalType.tkInheritItem.id()) {
        	if(node.getWinUserId() > 0) {
        		ThreeKingdomWarNode mostPowerfulNode = ThreeKingdomNodeManager.instance.getMostPowerfulNode(warRealm.getId(),defendAllianceId,islandId);
        		if(mostPowerfulNode != null) {
        			mostPowerfulNode.setInheritCount(mostPowerfulNode.getInheritCount() + 1); 
        			ThreeKingdomNodeManager.instance.updateWarNode(mostPowerfulNode);
        			LoggerService.debug("tkInherit item TakeEffect defendAllianceId:{},fromNode :{},toNode :{}",defendAllianceId,node.getNodeId(),mostPowerfulNode.getNodeId());
        			List<ViewTKWarFormation> fList = Lists.newArrayList();
        			ViewTKWarFormation view = new ViewTKWarFormation();
                    view.nodeId = node.getNodeId();
                    view.inheritCount = node.getInheritCount();
                    fList.add(view);
                    resp.formationList = fList;
        		}else {
        			LoggerService.error("cant find mostPowerfulNode defendAllianceId :{}",defendAllianceId);
        		}
        	}
        }
        
        boolean needUpdateFocus = (node.getItemId() == GlobalType.tkFocusItem.id() && node.getWinUserId() > 0);
        int defenderItemId = 0;
        if(node.getItemId() != 0) {
        	defenderItemId = node.getItemId();
        	TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(node.getItemId());
        	int effectType = itemConf.getEffectType();
        	if(effectType == 1 || resp.isAttackerWin) {
        		resp.breakItemScore = itemConf.getPoints();
        		ThreeKingdomUserActScore userActScore = ThreeKingdomCenterService.instance.findThreeKingdomUserActScore(war.getActId(), userId);
            	userActScore.addScore(itemConf.getPoints());
            	ThreeKingdomCenterService.instance.update(userActScore);
        		mailScore += itemConf.getPoints();
        	}
        }
        
        //处理嗜血道具
        if(itemBuff != null && itemBuff == GlobalType.tkBloodItem.id() && resp.isAttackerWin) {
        	TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(GlobalType.tkBloodItem.id());
        	Map<Integer, Integer> newSoldierMap = Maps.newHashMap();
    		double rate = itemConf.getWinEffect() * 0.001d;
    		Map<Integer, Integer> oldSoldiers = atkUser.getOldSoliders();
    		Map<Integer, Integer> currentSoldiers = atkUser.getNewSoliders();
    		
    		int maxTotalPop = atkUser.getMaxSoldierPop();
    		int currentPop = WarriorConfManager.getInstance().getWarriorPopulation(currentSoldiers);
    		int woundPop = maxTotalPop - currentPop;
    		int realHealPop = Math.min(woundPop, (int)(maxTotalPop * rate));
    		LoggerService.debug("tkBloodItem takeEffect maxTotalPop:{},currentPop:{},realHealPop:{}",maxTotalPop,currentPop,realHealPop);
    		Map<Integer, Integer> addSoldiers = Maps.newHashMap();
    		for(Entry<Integer, Integer> entry : oldSoldiers.entrySet()) {
    			if(GlobalType.isTitan(entry.getKey()) || GlobalType.isFighter(entry.getKey())) {
    				newSoldierMap.put(entry.getKey(),1);
    				continue;
    			}
    			int soldierMaxPop = (int)(entry.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey()) * (1 + atkUser.getDiceBuffAddSoldierRate()) );
    			int soldierCurrentPop = currentSoldiers.get(entry.getKey()) == null ? 0 : currentSoldiers.get(entry.getKey()) * WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey());
    			int soldierWoundPop = soldierMaxPop - soldierCurrentPop;
    			
    			double soldierWoundInTotalWoundRate = soldierWoundPop * 1d / woundPop;
    			
    			int addValue = (int)(realHealPop * soldierWoundInTotalWoundRate / WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey()));
    			if(addValue > 0) {
    				addSoldiers.put(entry.getKey(), addValue);
    			}
    			int value = (currentSoldiers.get(entry.getKey()) == null ? 0 : currentSoldiers.get(entry.getKey()) )+ addValue;
    			if(value > 0) {
    				newSoldierMap.put(entry.getKey(), value);
    			}
    		}
    		
    		atkUser.setNewSoliders(newSoldierMap);
    		if(addSoldiers.size() > 0) {
    			resp.bloodAddSoldiers = GameUtility.convertMapToIntList(addSoldiers);
    		}
    		resp.curSoldiers = GameUtility.convertMapToIntList(atkUser.getNewSoliders());
        }
        // 统计连胜次数
        if(resp.isAttackerWin) {
        	atkUser.setWinCount(atkUser.getWinCount() + 1);
        }else {
        	atkUser.setWinCount(0);
		}
        
        PvpMail pvpMail = ThreeKingdomBattleService.instance.createPvpMail(nodeId, false, warId, resp.isAttackerWin, battleResult.userIds, atkUser, node, battleResult.powerLoseMap, battleResult.battleReport,
                battleResult.survivedSoldierMap, battleResult.woundedSoliderMap, battleResult.deathSoliderMap, battleResult.killSoliderMap, battleResult.killSoldierPopMap, battleResult,
                request.itemId,mailScore,defenderItemId, atkInspire != null ? atkInspire.getBuffActive() : Lists.newArrayList(), defInspire != null ? defInspire.getBuffActive() : Lists.newArrayList(),resp.nodeScore);
        int logItemId = node.getItemId();
        if(node.getItemId() != 0) {//集群之力道具需要发完邮件后再将节点item设置0
        	TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(node.getItemId());
        	int effectType = itemConf.getEffectType();
        	if(effectType == 1 || resp.isAttackerWin) {
        		node.setItemId(0);
        	}
        }
        if(needUpdateFocus) {
        	//集群攻击被攻破要刷新整个岛的buff状态
    		List<ThreeKingdomWarNode> islandNodes = ThreeKingdomNodeManager.instance.getNodesByIslandId(node.getWarRealmId(), defendAllianceId, islandId);
    		List<ViewTKWarFormation> fList = Lists.newArrayList();
    		for(ThreeKingdomWarNode n : islandNodes) {
    			ViewTKWarFormation view = new ViewTKWarFormation();
    			view.nodeId = n.getNodeId();
                view.inheritCount = node.getInheritCount();
                view.focusCount = ThreeKingdomNodeManager.instance.getFocusItemCount(warRealm.getId(), defendAllianceId, islandId);
                fList.add(view);
                resp.formationList = fList;
    		}
        }
        
        resp.defenceBuffId = node.getItemId();
        WorldMessage message = new WorldMessage(atkUser.getServerId(), resp);
        WorldMessageManager.instance.send(message);
        // 先汇总之前的战报数据
        List<ThreeKingdomBattleLog> alliBattleLogs = ThreeKingdomCenterService.instance.findThreeKingdomBattleLogs(warId, attackAllianceId, defendAllianceId);
        ThreeKingdomBattleLog battleLog = ThreeKingdomCenterService.instance.threeKingdomBattleLog(resp, node, attackerLostPower, defenderLostPower, attackerOldPower, false, pvpMail, atkUser.getWinCount(), logItemId);
        alliBattleLogs.add(battleLog);
        if(islandId == 0 && node.getWinUserId() > 0) {
        	boolean islandDestroied = ThreeKingdomNodeManager.instance.checkIslandDestroy(warRealm.getId(), defendAllianceId, islandId);
        	if(islandDestroied) {
        		ThreeKingdomBaseDestroyLog baseDestroyLog = new ThreeKingdomBaseDestroyLog();
        		ThreeKingdomAlliInfo attAlli = ThreeKingdomActCenterManager.instance.findAlli(attackAllianceId);
        		ThreeKingdomAlliInfo defAlli = ThreeKingdomActCenterManager.instance.findAlli(defendAllianceId);
        		
        		baseDestroyLog.setWarId(warId);
        		baseDestroyLog.setAttAlliName(attAlli.getShortName());
        		baseDestroyLog.setAttServerId(attAlli.getServerId());
        		baseDestroyLog.setDefAlliName(defAlli.getShortName());
        		baseDestroyLog.setDefServserId(defAlli.getServerId());
        		baseDestroyLog.setBattleTime(Time.nowInt());
        		baseDestroyLog.setScore(activityConf.getCenterBreakPoint());
        		
        		ThreeKingdomCenterService.instance.createBaseDestroyLog(baseDestroyLog);
        	}
        	
        }
        
        ThreeKingdomNodeManager.instance.updateWarNode(node);
        ThreeKingdomWarUserManager.instance.update(atkUser);
        
        ThreeKingdomCenterService.instance.checkAllIslandDestroyed(warRealm, attackAllianceId, defendAllianceId, alliBattleLogs);
    }

    @Override
    public String getId() {
        return UUID.randomUUID().toString();
    }

}
