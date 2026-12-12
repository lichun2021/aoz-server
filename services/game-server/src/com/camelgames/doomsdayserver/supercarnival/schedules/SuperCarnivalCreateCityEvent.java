package com.camelgames.doomsdayserver.supercarnival.schedules;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.bean.*;
import com.camelgames.doomsdayserver.configs.AllianceBuildingCarnivalConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalDbToolManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRobAlli;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRobScoreLog;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.tools.Time;

public class SuperCarnivalCreateCityEvent extends ScheduleEvent {

	public static boolean citiesCreated = false;
	public static long warId = -1L;
	public static Set<Long> buildingNodeSet = new HashSet<>();
    public SuperCarnivalCreateCityEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        long now = Time.nowLong();
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war == null || !war.isSeizeHall()) {
            return;
        }
        if(citiesCreated && warId == war.getId())
        	return;
        if (war.isFight() && war.getStartTime() <= now && now <= war.getFinishTime() - Time.Minute*5) {
        	List<RankUnit> units = RankingManager.instance.get(RankInfoType.AlliancePower).topN(GlobalConf.instance.getKedayRank());
        	int i = 1;
        	for(RankUnit unit : units) {
        		SuperCarnivalWarRobAlli robAlli = SuperCarnivalDbToolManager.instance.findWarRobAlli(war.getId(), unit.getId());
        		if (robAlli == null) {
					AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(unit.getId());
					int superCarnivalSeizeHallAttackClock = allianceInfo.getSuperCarnivalSeizeHallAttackClock();
        			robAlli = new SuperCarnivalWarRobAlli();
        			robAlli.setWarId(war.getId());
        			robAlli.setAllianceId(unit.getId());
        			robAlli.setServerId(ConstantConfig.server_id);
        			robAlli.setRank(i);
					if (superCarnivalSeizeHallAttackClock >= 0 && i <= 3) {
						robAlli.setStartAttackTime(war.getStartTime() + superCarnivalSeizeHallAttackClock * Time.Hour);
					}
                    SuperCarnivalDbToolManager.instance.createWarRobAlli(robAlli);
                }
        		SuperCarnivalWarRobScoreLog robScoreLog = SuperCarnivalDbToolManager.instance.findWarRobScoreLog(war.getId(), unit.getId());
        		if(robScoreLog == null) {
        			robScoreLog = new SuperCarnivalWarRobScoreLog();
        			robScoreLog.setWarId(war.getId());
        			robScoreLog.setAllianceId(unit.getId());
        			robScoreLog.setServerId(ConstantConfig.server_id);
        			robScoreLog.setRank(i);
        			SuperCarnivalDbToolManager.instance.createWarRobScoreLog(robScoreLog);
        		}
        		if(i <= 3) {
        			AllianceCarnivalBuilding carnivalBuilding = AllianceBuildingService.instance.getAllianceCarnivalBuilding(unit.getId());
        			AllianceBuildingCarnivalConf conf = AllianceBuildingConfManager.getInstance().getCarnivalBuildingConfByLv(3-i);
        			boolean needCreateNode = false;
        			if(carnivalBuilding == null) {
        				carnivalBuilding = new AllianceCarnivalBuilding();
        				carnivalBuilding.setGid(conf.getGid());
        				carnivalBuilding.setLevel(3-i);
        				carnivalBuilding.setAllianceId(unit.getId());
        				carnivalBuilding.setScore(conf.getPoint());
        				carnivalBuilding.setNodeId(0);
        				
        				AllianceBuildingService.instance.createAllianceCarnivalBuilding(carnivalBuilding);
        				needCreateNode = true;

        			} else {
						if(carnivalBuilding.isDemolished()) {
							carnivalBuilding.setDemolished(false);
							carnivalBuilding.setLevel(3-i);
							carnivalBuilding.setScore(conf.getPoint());
							needCreateNode = true;
						} 
					}
        			
        			if(needCreateNode) {
        				//先找联盟主殿 没有联盟主殿找盟主cityNode
    					long sourceNodeId = 0;
    					AllianceBuildingInfo allianceCity = AllianceBuildingService.instance.getAllianceBuilding(unit.getId(), GlobalType.mapAllianceCity);
    					if(allianceCity != null && !allianceCity.isDemolished()) {
    						sourceNodeId = allianceCity.getNodeId();
    						LoggerService.debug("SuperCarnivalCreateCityEvent alliance:{},sourceNode:{}",unit.getId(),sourceNodeId);
    					}else {
    						AllianceMember chief = AllianceService.instance.getAllianceChief(unit.getId());
    						UserInfo userChief = AccountService.instance.getUserInfo(chief.getUserId());
    						sourceNodeId = userChief.getCityNodeId();
    						LoggerService.debug("SuperCarnivalCreateCityEvent allianceChief:{},sourceNode:{}",chief.getUserId(),sourceNodeId);
    					}

    					MapNode targetNode = WorldMapManager.instance.findNearestEmptyNode(sourceNodeId);
    					LoggerService.debug("SuperCarnivalCreateCityEvent success alliance:{},node:{}",unit.getId(),targetNode.getId());
    					carnivalBuilding.setNodeId(targetNode.getId());
    					AllianceBuildingService.instance.updateAllianceCarnivalBuilding(carnivalBuilding);

    					MapNodeManager.getInstance().createAllianceCarnivalCityNode(targetNode.getId(), unit.getId(),conf.getLevel(), carnivalBuilding.getAllianceId(),conf.getPoint());
        			}
					
        		}
        		i++;
        	}
        	citiesCreated = true;
			warId = war.getId();
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
