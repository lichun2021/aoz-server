package com.camelgames.doomsdayserver.service.building;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.bean.AcademyTech;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AcademyTechService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserTaskService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceMissionService;
import com.camelgames.doomsdayserver.service.operatelog.OperateRecruitSoldierLogService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

public class BarracksOperator extends BuildingOperator {

    protected Building doProduce(List<BuildingProduction> newProdList, boolean directComplete, boolean useMojo ,Long syncEquipId) {
    	UserInfo userInfo = AccountService.instance.getUserInfo(building.getUserId());
    	
        int populaiton = 0;
        for (int i = 0; i < newProdList.size(); i++) {
            BuildingProduction bp = newProdList.get(i);
            addProduction(bp.getProductionType(), bp.getProductionCount());
            WarriorConf wc = WarriorConfManager.getInstance().getWarriorConf(bp.getProductionType());
            populaiton += wc.getPopulation() * bp.getProductionCount();
            
            //科技兵种验证前置科技
            if(building.getGid() == GlobalType.cityHightechBarrack.id()){
            	List<Integer> pretec = wc.getPreTechData();
            	if(pretec != null){
            		int tecGid = pretec.get(0);
            		int level = pretec.get(1);
            		AcademyTech tech = AcademyTechService.instance.getAcademyTech(userInfo.getId());
                    Assertion.isTrue(tech.getLevel(tecGid) >= level, RPCErrorType.ErrorDataError, "user %d gid %d current level %d, upgrade level %d", userInfo.getId(), tecGid, tech.getLevel(tecGid), level);
            	}
            }
            if(building.getGid() == GlobalType.zombiePetBuilding.id()){
                Building mainBuilding = CityService.instance.getBuilding(userInfo, GlobalType.cityMajorCity.id());
                Assertion.isTrue(mainBuilding.getLevel() >= wc.getBuildingLevel(), RPCErrorType.ErrorDataError, "user %d build ZombieSolider needMainCitylv %d current level %d", userInfo.getId(), wc.getBuildingLevel(), mainBuilding.getLevel());
                int totalIntimacyLv = ZombiePetService.instance.getAllPetIntimacyLv(userInfo);
                Map<Integer,Integer> bioSoldierNeedIntimacySumLvMap = GlobalConf.instance.getBioSoldierNeedIntimacySumLvMap();
                int needLv = bioSoldierNeedIntimacySumLvMap.get(bp.getProductionType());
                Assertion.isTrue(totalIntimacyLv >= needLv, RPCErrorType.ErrorDataError, "user %d build ZombieSolider needTotalIntimacyLv %d current level %d", userInfo.getId(), needLv, totalIntimacyLv);
            }
        }

        // get production use time
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        if (building.getGid() == GlobalType.cityWall.id()) {
            checkProducePupplet(populaiton);
        } else if (building.getGid() == GlobalType.zombiePetBuilding.id()) {
            checkProduceAngle(user, populaiton);
        } else {
            checkProduceCount(user, populaiton);
        }

        int useTime = WarriorConfManager.getInstance().calcRecuteFinishTime(building.getProduction());
        List<Reward> cost = WarriorConfManager.getInstance().calcWarriorCost(building.getProduction(), 0);
        if (building.getGid() == GlobalType.zombiePetBuilding.id()) {
            for (Reward c : cost) {
                if (c.getId() == GlobalType.guardianXp.id()) {
                    Assertion.isTrue(user.getGuardianXp() >= c.getCount(), RPCErrorType.ErrorDataError, "user %d guardian xp not enough", user.getId());
                }
            }
        }
        useTime = CityService.instance.getAllUpRecruit(user, building.getGid(), building.getLevel(), useTime);
        OperateRecruitSoldierLogService.instance.logRecruitSolider(building);
        doProduceCommon(user, useTime, cost, directComplete, useMojo);

        if (building.getGid() == GlobalType.cityBarracks.id()) {
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.TotalRecruitInfantry, populaiton);
        } else if (building.getGid() == GlobalType.cityMachineBarrack.id()) {
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.TotalRecruitCavalry, populaiton);
        } else if (building.getGid() == GlobalType.cityHightechBarrack.id()) {
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.TotalRecruitArcher, populaiton);                
        } else if (building.getGid() == GlobalType.zombiePetBuilding.id()) {
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.ZombieSoldierRecruit, populaiton);
        }
        
        return building;
    }

    private void checkProducePupplet(int recCount) {
        Assertion.isTrue(GlobalConf.instance.getPuppetBuildingLevel() <= building.getLevel(), RPCErrorType.ErrorDataError, " wall checkProduceCount level userId=[" + building.getUserId()
                + "] wall level [" + building.getLevel() + "]");
        Assertion.isTrue(GlobalConf.instance.getPuppetLevelCount() * (building.getLevel() + 1) >= recCount, RPCErrorType.ErrorDataError, " wall checkProduceCount userId=[" + building.getUserId()
                + "] recuirt puppet Count [" + recCount + "]");
    }

    private void addProduction(int productionGid, int addCount) {
        if (addCount <= 0) {
            throw RPCExceptions.unknow();
        }
        WarriorConf wc = WarriorConfManager.getInstance().getWarriorConf(productionGid);
        if(!GlobalType.isZombieSolider(productionGid)){//丧尸兵不走本建筑等级限制（策划要求）
            Assertion.isTrue(building.getLevel() >= wc.getBuildingLevel(), RPCErrorType.ErrorDataError, "build [%d] level [%d] is less than %d", building.getGid(), building.getLevel(), wc
                    .getBuildingLevel());
            ZombiePetService.instance.logOperateZombieSolider(building.getUserId(), productionGid, addCount, 0);
        }
       
        building.addProduction(productionGid, addCount);
    }

    protected void doHarvestProduce() {
        List<BuildingProduction> pList = new ArrayList<BuildingProduction>(building.getProduction());
        building.clearProduction();
        building.setStatus(GameEnums.BuildingStatus.idle);
        CityService.instance.update(building);

        UserInfo uInfo = AccountService.instance.getUserInfo(building.getUserId());
        UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(uInfo.getId());
        int oldPower = ups.getPower();

        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (BuildingProduction bp : pList) {
            map.put(bp.getProductionType(), bp.getProductionCount());
        }
        if (building.getGid() == GlobalType.cityWall.getId()) {
            ArmyService.instance.harvestPuppets(uInfo, map);
            UserStatisticService.instance.refreshDefence(uInfo);
        } else {
            if (building.getGid() == GlobalType.zombiePetBuilding.id()) {
             // 累计招募$0单位僵尸士兵
                UserTaskService.instance.recordZombieSoldierRecruit(uInfo.getId(), map);
            }
            ArmyService.instance.addSoldiers(uInfo, map, "barracksHarvest");
            UserTaskService.instance.recordAccumulatedSolider(uInfo.getId(), map);
            UserAchieveService.instance.recordAch(uInfo.getId(), AchieveCate.RecruitSoldier, null, null, map);
            RandomTaskService.instance.recordRecruitSolider(uInfo.getId(), map);
            UserStatisticService.instance.refreshTroop(uInfo);
            CycleGroupRankActManager.instance.recordProduceSolider(uInfo, map);
            SuperCycleManager.instance.recordRecruit(uInfo, map);
            UserDailyTaskService.instance.recordProduceSolider(uInfo, map);
            AllianceMissionService.instance.recordRecruitSoliders(uInfo.getId(), uInfo.getAllianceId(), map);
            UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(uInfo, UserPromoteActiveTaskType.power, WarriorConfManager.getInstance().getWarriorPower(map));

            UserRealmTaskService.instance.recordSoldierWithCountMap(uInfo.getId(), RealmTaskType.RecruitSoldier, map);
        }
        CommonResponse.getMessage(building.getUserId()).setHarvestData(building.getId(), map);
        int newPower = ups.getPower();
        RandomTaskService.instance.recordPowerChange(uInfo.getId(), newPower - oldPower);
        OperateLogService.instance.logAddTroop(uInfo.getId(), map);
        UserRealmExciteService.instance.recordRecruit(uInfo.getId(), map);
        
        LegendWarService.instance.addSoldiers(uInfo.getId(), map);
        ExpeditionWarService.instance.addSoldiers(uInfo.getId(), map);
    }

    public void checkProduceCount(UserInfo user, int count) {
        int maxCount = GlobalConf.instance.getRecruitWarriorBaseCount() + CityService.instance.getUserEffectValue(user, TechEffectType.recruitLimit);
        if (count > maxCount || count == 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, " BarracksOperator.checkProduceCount userId=[" + user.getId() + "] recuirt soldiers Count [" + count + "] maxCount=[" + maxCount
                    + "]");
        }
    }

    public void checkProduceAngle(UserInfo user, int count) {
        int max = GlobalConf.instance.getRecruitWarriorBaseCount() + CityService.instance.getUserEffectValue(user, TechEffectType.angelRecruimentLimit);
        Assertion.isTrue(count <= max, RPCErrorType.ErrorDataError, "user %d max single recuriment count is %d less than %d", user.getId(), max, count);
    }

}
