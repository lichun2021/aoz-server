package com.camelgames.doomsdayserver.supercarnival;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.AllianceCarnivalBuilding;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceBuildingCarnivalConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapCarnivalBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapCity;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapDefenceTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalRobAlliance;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRobAlli;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRobScoreLog;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.doomsdayserver.world.AllianceCarnivalCityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.tools.Time;

public class SuperCarnivalRobService {

    public static SuperCarnivalRobService instance = new SuperCarnivalRobService();
    
    long lastUpdateScoreTime;
    int updateScoreInterval = 60000;

    public void updateScore() {
    	SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
    	if(war == null || !war.isSeizeHall())
    		return;
        long nowTime = Time.nowLong();
        
        if (war.isFight()) {
        	if (nowTime - lastUpdateScoreTime >= updateScoreInterval) {
            	List<SuperCarnivalWarRobAlli> robAllis = SuperCarnivalDbToolManager.instance.findWarRobAllisByWarId(war.getId());
            	for(SuperCarnivalWarRobAlli robAlli : robAllis) {
            		if(robAlli.getRank() <= 3) {
            			AllianceCarnivalBuilding building = AllianceBuildingService.instance.getAllianceCarnivalBuilding(robAlli.getAllianceId());
            			if(building == null) {
            				LoggerService.debug("SuperCarnivalRobService updateScore building is null allianceId : {}",robAlli.getId());
            				continue;
            			}
            			AllianceBuildingCarnivalConf buildingConf = AllianceBuildingConfManager.getInstance().getCarnivalBuildingConfByLv(building.getLevel());
            			MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(building.getNodeId());
            			LoggerService.debug("SuperCarnivalRobService updateScore allianceId:{}, mapNode:{},gid:{}",robAlli.getAllianceId(),mapNode.getId(),mapNode.getGid());
            			AllianceCarnivalCityNode carnivalCityNode = (AllianceCarnivalCityNode)mapNode;
            			if(building.getScore() > 0 && !carnivalCityNode.getDefendTroops().isEmpty()) {
            				long defendUserId = carnivalCityNode.getFirstDefenceUser();
            				UserInfo defUser = AccountService.instance.getUserInfo(defendUserId);
            				WorldUser defWorldUser = WorldUserManager.getInstance().getUserRead(defendUserId);
            				if(defWorldUser == null)
            					continue;
            				SuperCarnivalWarRobAlli defAlliance = SuperCarnivalDbToolManager.instance.findWarRobAlli(war.getId(), defUser.getAllianceId());
            				if(defAlliance == null) {
            					continue;
            				}
            				//到休战时间要遣返部队
            				if(!robAlli.canInBattle(nowTime) || !defAlliance.canInBattle(nowTime) && !carnivalCityNode.isInBattle()) {
//            					LoggerService.debug("SuperCarnivalRobService now :{},robAlli:{},caninbattle:{} ,defAlli:{},caninbattle:{}",nowTime,robAlli.getAllianceId(),robAlli.canInBattle(nowTime),defAlliance.getAllianceId(),defAlliance.canInBattle(nowTime));
            					Map<Long,Long> troopUsers = carnivalCityNode.getDefendTroops();
                				for(Long troopId : troopUsers.keySet()) {
                					TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopUsers.get(troopId), troopId);
                					TroopService.instance.withdraw(troopInfo);
                					LoggerService.debug("SuperCarnivalRobService can not in battle removeTroop:{}",troopInfo.getUserId());
                				}
                				continue;
            				}
            				
            				if(defWorldUser.getFromServerId() == ConstantConfig.server_id)//只有敌对服才能加分
            					continue;
            				if(defUser.getAllianceId() <= 0) {
            					LoggerService.debug("SuperCarnivalRobService defUser has no alliance building:{},defUser:{}",building.getAllianceId(),defUser.getId());;
            					continue;
            				}
            				
            				
            				//每个联盟有掠夺积分上限
            				int maxScore = GlobalConf.instance.getKeDayMaxPointMap().get(defAlliance.getRank());
            				if(defAlliance.getScore() >= maxScore) {
            					defAlliance.setScore(maxScore);
            					if(!carnivalCityNode.isInBattle()) {
            						Map<Long,Long> troopUsers = carnivalCityNode.getDefendTroops();
                    				for(Long troopId : troopUsers.keySet()) {
                    					TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopUsers.get(troopId), troopId);
                    					TroopService.instance.withdraw(troopInfo);
                    					LoggerService.debug("SuperCarnivalRobService maxScore alliance:{},removeTroop:{}",defAlliance.getId(),troopInfo.getUserId());
                    				}
            					}
            					SuperCarnivalDbToolManager.instance.updateWarRobAlli(defAlliance);
            					continue;
            				}
//            				int totalPower = 0;
//            				//部队总战力
//            				Map<Long,Long> troopUsers = carnivalCityNode.getDefendTroops();
//            				for(Long troopId : troopUsers.keySet()) {
//            					TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopUsers.get(troopId), troopId);
//            					totalPower += WarriorConfManager.getInstance().getWarriorPowerWithoutTitanAndFighter(troopInfo.getSoldiers()) ;
//            				}
            				
            				Map<Long,Long> troopUsers = carnivalCityNode.getDefendTroops();
            				int totalPop = 0;
            				for(Long troopId : troopUsers.keySet()) {
            					TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopUsers.get(troopId), troopId);
            					totalPop += troopInfo.getSoldierPop();
            				}
            				
            				int score = buildingConf.getRate();
            				int realScore = Math.min(building.getScore(), (int)(score * totalPop * 0.002f));
            				int canRobMaxScore = maxScore - (int)defAlliance.getScore();
            				realScore = Math.min(realScore, canRobMaxScore);
            				//夺分日志
            				SuperCarnivalWarRobScoreLog robScoreLog = SuperCarnivalDbToolManager.instance.findWarRobScoreLog(war.getId(), defAlliance.getAllianceId());
            				SuperCarnivalWarRobScoreLog buildingLostScoreLog = SuperCarnivalDbToolManager.instance.findWarRobScoreLog(war.getId(), building.getAllianceId());
            				
            				if(robScoreLog != null) {
            					robScoreLog.setRobScore(robScoreLog.getRobScore() + realScore);
            					SuperCarnivalDbToolManager.instance.updateWarRobScoreLog(robScoreLog);
            				}
            				if(buildingLostScoreLog != null) {
            					buildingLostScoreLog.setLostScore(buildingLostScoreLog.getLostScore() + realScore);
            					SuperCarnivalDbToolManager.instance.updateWarRobScoreLog(buildingLostScoreLog);
            				}
            				
            				building.decScore(realScore);
            				AllianceBuildingService.instance.updateAllianceCarnivalBuilding(building);
            				defAlliance.addScore(realScore);
            				SuperCarnivalDbToolManager.instance.updateWarRobAlli(defAlliance);
            				LoggerService.debug("SuperCycle defenAlliance addScore alliance:{},addScore:{},score:{} ",defAlliance.getAllianceId(),realScore, defAlliance.getScore());
            				
            				SuperCycleWar cycleWar = SuperCycleService.instance.getCurrentWar();
            				
            				AllianceInfo alli = AllianceService.instance.getAllianceInfo(defAlliance.getAllianceId());
            	            if (alli != null && cycleWar!= null) {//大循环总分加分
            	            	AllianceMember chief = AllianceService.instance.getAllianceChief(alli.getId());
            	            	UserInfo userInfo = AccountService.instance.getUserInfo(chief.getUserId());
            	            	
            	            	String userName = "#" + userInfo.getFromServerId() + " " + userInfo.getName();
            	                String alliName = "";
    	                        userName = "#" + userInfo.getFromServerId() + " (" + alli.getShortName() + ") " + userInfo.getName();
    	                        alliName = "#" + userInfo.getFromServerId() + " (" + alli.getShortName() + ") " + alli.getName();
            	            	SuperCycleBatchOperation o = new SuperCycleBatchOperation();
                		        o.setUserId(chief.getUserId());//为了在不同的游戏服创建log 指定盟主是log的uid
                		        o.setAllianceId(defAlliance.getAllianceId());
                		        o.setServerId(defAlliance.getServerId());
                		        o.setWarId(cycleWar.getId());
                		        o.setCityLvl(0);
                		        o.addScore(SuperCycleType.carnival_rob_score, realScore, userName, alliName);
                		        AccountService.instance.getStorageManager().create(o);
            	                
            	                LoggerService.debug("SuperCycleBatchOperation addScore warId:{} alliance:{},totalPop:{},score:{} ",cycleWar.getId(),defAlliance.getAllianceId(),totalPop, realScore);
            	            }
            				
            	            AllianceInfo buildingAlliance = AllianceService.instance.getAllianceInfo(building.getAllianceId());
            	            if(buildingAlliance != null && cycleWar!= null) {
            	            	AllianceMember chief = AllianceService.instance.getAllianceChief(buildingAlliance.getId());
            	            	UserInfo userInfo = AccountService.instance.getUserInfo(chief.getUserId());
            	            	SuperCycleBatchOperation o2 = new SuperCycleBatchOperation();
                		        o2.setUserId(chief.getUserId());
                		        o2.setAllianceId(building.getAllianceId());
                		        o2.setServerId(ConstantConfig.server_id);
                		        o2.setWarId(cycleWar.getId());
                		        o2.setCityLvl(0);
                		        String userName = "#" + userInfo.getFromServerId() + " " + userInfo.getName();
            	                String alliName = "";
    	                        userName = "#" + userInfo.getFromServerId() + " (" + buildingAlliance.getShortName() + ") " + userInfo.getName();
    	                        alliName = "#" + userInfo.getFromServerId() + " (" + buildingAlliance.getShortName() + ") " + buildingAlliance.getName();
                		        o2.addScore(SuperCycleType.carnival_lost_score, realScore, userName, alliName);
                		        AccountService.instance.getStorageManager().create(o2);
                		        
                		        LoggerService.debug("SuperCycleBatchOperation lostScore warId:{}, alliance:{},totalPop:{},score:{}",cycleWar.getId(),buildingAlliance.getId(),totalPop, realScore);
            	            }
            	            
            				
            			}else if(building.getScore() <= 0 && !carnivalCityNode.getDefendTroops().isEmpty() && !carnivalCityNode.isInBattle()) {
            				long defendUserId = carnivalCityNode.getFirstDefenceUser();
            				UserInfo userInfo = AccountService.instance.getUserInfo(defendUserId);
            				if(userInfo != null && userInfo.getAllianceId() != carnivalCityNode.getAllianceId()) {
            					Map<Long,Long> troopUsers = carnivalCityNode.getDefendTroops();
                				for(Long troopId : troopUsers.keySet()) {
                					TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopUsers.get(troopId), troopId);
                					TroopService.instance.withdraw(troopInfo);
                				}
            				}
            			}
            			carnivalCityNode.setScore(building.getScore());
            			carnivalCityNode.needSync();
            			carnivalCityNode.update();
            			LoggerService.debug("SuperCarnivalRobService updateScore alliance:{}, carnivalCityNode:{}, score:{}",robAlli.getAllianceId(),carnivalCityNode.getId(),carnivalCityNode.getScore());
            		}
            	}
            }
        }else if(war.isFinish() && war.getFinishTime() <= nowTime && nowTime <= war.getFinishTime() + 5*Time.Hour) {
        	List<SuperCarnivalWarRobAlli> robAllis = SuperCarnivalDbToolManager.instance.findWarRobAllisByWarId(war.getId());
        	for(SuperCarnivalWarRobAlli robAlli : robAllis) {
        		if(robAlli.getRank() <= 3) {
        			AllianceCarnivalBuilding building = AllianceBuildingService.instance.getAllianceCarnivalBuilding(robAlli.getAllianceId());
        			if(building == null) {
        				LoggerService.debug("SuperCarnivalRobService updateScore building is null allianceId : {}",robAlli.getId());
        				continue;
        			}
        			if(building.isDemolished())
        				continue;
        			
        			MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(building.getNodeId());
        			AllianceCarnivalCityNode carnivalCityNode = (AllianceCarnivalCityNode)mapNode;
        			if(carnivalCityNode.isInBattle()) {
        				LoggerService.debug("carnivalCityNode is in battle alliance:{} nodeId:{}",carnivalCityNode.getAllianceId(),carnivalCityNode.getId());
        				continue;
        			}
        				
        			if(!carnivalCityNode.getDefendTroops().isEmpty()) {
        				Map<Long,Long> troopUsers = carnivalCityNode.getDefendTroops();
        				for(Long troopId : troopUsers.keySet()) {
        					TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopUsers.get(troopId), troopId);
        					TroopService.instance.safeRemove(troopInfo);
        				}
        			}
        			
        			carnivalCityNode.needSync();
        			carnivalCityNode.delete();
        			building.setDemolished(true);
        			AllianceBuildingService.instance.updateAllianceCarnivalBuilding(building);
        		}
        	}
        }
    }
    
    public ViewSuperCarnivalRobAlliance getSuperCarnivalRobAllianceView(SuperCarnivalWarRobAlli robAlli, long startTime) {
    	ViewSuperCarnivalRobAlliance view = new ViewSuperCarnivalRobAlliance();
    	AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(robAlli.getAllianceId());
		ViewServerInfo serverInfo = GSService.instance.getServerInfo(robAlli.getServerId());
    	view.name = allianceInfo.getName();
		view.flag = allianceInfo.getFlag();
    	view.id = allianceInfo.getId();
    	view.shortName = allianceInfo.getShortName();
    	view.serverId = robAlli.getServerId();
    	view.rank = robAlli.getRank();
		view.flagIcon = serverInfo.flagIcon;
		view.robScore = robAlli.getScore();
    	if(view.rank <= 3) {
    		AllianceCarnivalBuilding carnivalBuilding = AllianceBuildingService.instance.getAllianceCarnivalBuilding(robAlli.getAllianceId());
    		if(carnivalBuilding != null) {
    			view.x = MapNode.idToX(carnivalBuilding.getNodeId());
    			view.y = MapNode.idToY(carnivalBuilding.getNodeId());
    		}
			RPCSyncMapCarnivalBuilding.Request request = new RPCSyncMapCarnivalBuilding.Request();
			request.serverId = robAlli.getServerId();
			request.nodeId = carnivalBuilding.getNodeId();
			RPCSyncMapCarnivalBuilding.Response msg = GSService.instance.tryForwardRequest(request.serverId, request, RPCSyncMapCarnivalBuilding.Response.class);
			ViewMapNode buildingNode = msg.buildingData;
			if(buildingNode != null) {
				if(buildingNode.score != null) {
					if(buildingNode.score <= 0) {
						view.buildingStatus = GameEnums.SuperCarnivalBuildingStatus.scoreZero.id();
					}else {
						List<ViewMapDefenceTroop> defenceTroops = buildingNode.defenceTroops;
						if(defenceTroops != null && defenceTroops.size() > 0) {
							ViewMapDefenceTroop viewMapDefenceTroop = defenceTroops.get(0);
							ViewMapCity city = viewMapDefenceTroop.city;
							if(city.allianceId == carnivalBuilding.getAllianceId()) {
								view.buildingStatus = GameEnums.SuperCarnivalBuildingStatus.canAttack.id();
							}else {
								view.buildingStatus = GameEnums.SuperCarnivalBuildingStatus.occupy.id();
								view.defAlliShortName = city.allianceShortName;
							}
						}else {
							if(!robAlli.canInBattle(Time.nowLong())) {
								view.buildingStatus = GameEnums.SuperCarnivalBuildingStatus.truce.id();
							}else {
								view.buildingStatus = GameEnums.SuperCarnivalBuildingStatus.canAttack.id();
							}
						}
					}
				}
			}
			view.warStartTime = startTime;
			view.startAttackTime = robAlli.getStartAttackTime() == 0 ? (24 - GlobalConf.instance.getKeDayBattleTime()) : (robAlli.getStartAttackTime() - startTime) / Time.Hour;
    	}
    	return view;
    }
    
    public List<ViewSuperCarnivalRobAlliance> getSuperCarnivalRobAllianceViewList(){
    	List<ViewSuperCarnivalRobAlliance> resultList = new ArrayList<>();
    	SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
    	if(war != null && war.isFight()) {
    		List<SuperCarnivalWarRobAlli> robAlliances = SuperCarnivalDbToolManager.instance.findAllWarRobAllisByWarId(war.getId());
    		for(SuperCarnivalWarRobAlli robAlli : robAlliances) {
    			ViewSuperCarnivalRobAlliance view = getSuperCarnivalRobAllianceView(robAlli, war.getStartTime());
    			resultList.add(view);
    		}
    	}
    	
    	return resultList;
    }
    
    public boolean canEnterCarnivalCity(long warId,long userId, AllianceCarnivalCityNode carnivalCityNode) {
    	UserInfo userInfo = AccountService.instance.getUserInfo(userId);
    	if(userInfo == null)
    		return false;
    	if(!userInfo.hasAlliance())
    		return false;
    	
    	SuperCarnivalWarRobAlli robAlli = SuperCarnivalDbToolManager.instance.findWarRobAlli(warId, userInfo.getAllianceId());
    	WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userInfo.getId());
    	if(worldUser == null)
    		return false;
    	if(worldUser.getFromServerId() == ConstantConfig.server_id) {
    		return userInfo.getAllianceId() == carnivalCityNode.getAllianceId();
    	}else {
    		if(carnivalCityNode.getUserId() == UserInfo.NO_USER) {
    			return robAlli != null;
    		}else {
				WorldUser nodeUser = WorldUserManager.getInstance().getUserRead(carnivalCityNode.getUserId());
				return nodeUser != null && nodeUser.getAllianceId() == worldUser.getAllianceId();
			}
		}
    	
    }
}
