package com.camelgames.doomsdayserver.service.building;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.DefenceTowerTech;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.DefenceTowerConf;
import com.camelgames.doomsdayserver.configs.DefenceTowerConf.DefenceTowerLevelConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.DefenceTowerService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

public class DefenceTowerOperator extends BuildingOperator {
    private void checkCondition(UserInfo userInfo, int gid, int level) {
        LoggerService.debug("user %d upgrade defence tower tech %d to level %d", userInfo.getId(), gid, level);
        DefenceTowerTech tech = DefenceTowerService.instance.getDefenceTowerTech(userInfo.getId());
        Assertion.isTrue(tech.getLevel(gid) == level - 1, RPCErrorType.ErrorDataError, "user %d gid %d current level %d, upgrade level %d", userInfo.getId(),
                gid, tech.getLevel(gid), level);

        DefenceTowerConf conf = ConfigManager.getInstance().getDefenceTowerConfMap().get(gid);
        DefenceTowerService.instance.checkBuildingPreCondition(userInfo, conf, level, true);
    }

    @Override
    protected Building doProduce(List<BuildingProduction> newProdList, boolean directComplete, boolean useMojo, Long syncEquipId) {
        BuildingProduction bp = newProdList.get(0);
        int techGid = bp.getProductionType();
        int techLevel = bp.getProductionCount();

        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        checkCondition(user, techGid, techLevel);

        DefenceTowerConf conf = ConfigManager.getInstance().getDefenceTowerConfMap().get(techGid);
        DefenceTowerLevelConf lvConf = conf.getLevelConf(techLevel);

        int useTime = lvConf.getUseTime();
        float timeOff = CityService.instance.getUserEffectValue(user, TechEffectType.researchSpeed) / ConstantConfig.base_percent_value;
        useTime = (int) (useTime / (1 + timeOff));
        building.clearProduction();
        building.addProduction(techGid, techLevel);
        building.setCanRequestHelp(true);
        CityService.instance.update(building);
        List<Reward> cost = new ArrayList<Reward>(lvConf.getBuildCost());
        doProduceCommon(user, useTime, cost, directComplete, useMojo);

        addHarvestTechLog(techGid, techLevel, "prod");
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.DefenceTowerLevel, techGid,techLevel);
        return building;
    }

    @Override
    protected void doHarvestProduce() {
        UserInfo uInfo = AccountService.instance.getUserInfo(building.getUserId());
        BuildingProduction bp = building.getProduction().get(0);
        int techGid = bp.getProductionType();
        int techLevel = bp.getProductionCount();
        building.setStatus(GameEnums.BuildingStatus.idle);
        CityService.instance.update(building);
        DefenceTowerService.instance.finishResearch(uInfo, techGid, techLevel);
        CommonResponse.getMessage(building.getUserId()).setHarvestData(building.getId(), Lists.newArrayList(techGid, techLevel));
        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);

        addHarvestTechLog(techGid, techLevel, "harv");
        //UserDailyTaskService.instance.record(uInfo, DailyTaskType.UpgradeAcademyTech, UserDailyTaskLog.DefaultTimes);
        //OpenServerActivityService.instance.recordGatherResourceStarTroopQueue(building.getUserId());
    }

    @Override
    public void cancelProduce() {
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        BuildingProduction bp = building.getProduction().get(0);
        int techGid = bp.getProductionType();
        int techLevel = bp.getProductionCount();
        DefenceTowerConf conf = ConfigManager.getInstance().getDefenceTowerConfMap().get(techGid);
        DefenceTowerLevelConf lvConf = conf.getLevelConf(techLevel);

        List<Reward> cost = new ArrayList<Reward>(lvConf.getBuildCost());
        RewardService.getInstance().giveRewardByOff(user, cost, ConstantConfig.return_reward_off);
        building.clearProduction();
        building.setStatus(GameEnums.BuildingStatus.idle);
        CityService.instance.update(building);
        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);
    }

    public void addHarvestTechLog(int gid, int level, String desc) {
        try {
            RewardLog log = new RewardLog(gid, level, 0, String.valueOf(building.getId()), String.valueOf(building.getLevel()), desc);
            log.setLogName("defence_tower_tech");
            RequestContext.addRewardLog(building.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add finish defence_tower_tech log error");
        }
    }
}
