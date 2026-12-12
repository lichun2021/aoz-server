package com.camelgames.doomsdayserver.service.building;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.bean.Army;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.WarriorUpgradeConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class DrillFieldOperator extends BuildingOperator {

    @Override
    protected Building doProduce(List<BuildingProduction> newProdList, boolean directComplete, boolean useMojo, Long syncEquipId) {
        Assertion.isTrue(newProdList.size() == 1, RPCErrorType.ErrorDataError, "user %d building prod size %d error", building.getUserId(), building.getGid(), newProdList.size());
        Assertion.isTrue(building.isIdle(), RPCErrorType.ErrorDataError, "user %d building %d is not idle", building.getUserId(), building.getGid());
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());

        BuildingProduction bp = newProdList.get(0);

        boolean angle = WarriorConfManager.getInstance().getWarriorConf(bp.getProductionType()).getWtype() == WarriorType.angel;

        WarriorUpgradeConf curConf = ConfigManager.getInstance().getWarriorUpgradeConfMap().get(bp.getProductionType());
        Assertion.notNull(curConf, RPCErrorType.ErrorDataError, "user %d current warrior is null", user.getId());

        boolean ok = true;
        for (Reward pre : curConf.getPreBuildings()) {
            Building build = CityService.instance.getMaxLevelBuilding(user, pre.getId());
            if (build == null || build.getLevel() < pre.getLevel()) {
                ok = false;
            }
        }
        if(angle){
            int totalIntimacyLv = ZombiePetService.instance.getAllPetIntimacyLv(user);
            Assertion.isTrue(totalIntimacyLv >= curConf.getIntimacySumLv(), RPCErrorType.ErrorDataError, "user %d pre building error", user.getId());
        }
        Assertion.isTrue(ok, RPCErrorType.ErrorDataError, "user %d pre building error", user.getId());

//        WarriorUpgradeConf nextConf = ConfigManager.getInstance().getWarriorUpgradeConfMap().get(curConf.getUpgradeGid());
//        Assertion.notNull(nextConf, RPCErrorType.ErrorDataError, "user %d next warrior is null", user.getId());
//        if (angle) {
//            Assertion.isTrue(bp.getProductionCount() <= GlobalConf.instance.getAngelUpgradeMaxNum(), RPCErrorType.ErrorDataError, "user %d drill field %d limit erro", user.getId(), bp
//                    .getProductionCount());
//        } else {
//         
//        }
        WarriorConf wc = WarriorConfManager.getInstance().getWarriorConf(bp.getProductionType());
        Assertion.isTrue(bp.getProductionCount() * wc.getPopulation() <= GlobalConf.instance.getDrillFieldMaxNum(), RPCErrorType.ErrorDataError, "user %d drill field %d limit erro", user.getId(), bp
                .getProductionCount());
        Map<Integer, Integer> armyRemoveSoliders = Maps.newHashMap();
        armyRemoveSoliders.put(bp.getProductionType(), bp.getProductionCount());
        Army army = ArmyService.instance.getUserArmy(user.getId());
        army.removeSoldiers(armyRemoveSoliders);
        ArmyService.instance.update(army);

        List<Reward> cost = RewardUtil.multiRewards(curConf.getCosts(), bp.getProductionCount());
        int useTime = bp.getProductionCount() * curConf.getRecruitTime();

        building.clearProduction();
        building.addProduction(curConf.getUpgradeGid(), bp.getProductionCount());
        useTime = CityService.instance.getAllUpRecruit(user, building.getGid(), building.getLevel(), useTime);
        doProduceCommon(user, useTime, cost, directComplete, useMojo);
        UserStatisticService.instance.refreshTroop(user);
        return building;
    }

    @Override
    protected void doHarvestProduce() {
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());

        List<BuildingProduction> pList = Lists.newArrayList(building.getProduction());
        building.clearProduction();
        building.setStatus(BuildingStatus.idle);
        CityService.instance.update(building);

        UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
        int oldPower = ups.getPower();
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (BuildingProduction bp : pList) {
            map.put(bp.getProductionType(), bp.getProductionCount());
        }
        ArmyService.instance.addSoldiers(user, map, "DrillFieldHarvest");
        CommonResponse.getMessage(building.getUserId()).setHarvestData(building.getId(), map);
        UserStatisticService.instance.refreshTroop(user);
        int newPower = ups.getPower();
        RandomTaskService.instance.recordPowerChange(user.getId(), newPower - oldPower);
        int addPower = WarriorConfManager.getInstance().getWarriorPower(map);
        UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(user, UserPromoteActiveTaskType.power, addPower);
        UserRealmTaskService.instance.recordSolider(user.getId(), RealmTaskType.RecruitSoldier, map);
        UserDailyTaskService.instance.recordUpgradeSolider(user, map);
        LegendWarService.instance.addSoldiers(user.getId(), map);
        ExpeditionWarService.instance.addSoldiers(user.getId(), map);
    }

}
