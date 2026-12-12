package com.camelgames.doomsdayserver.service.building;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.bean.AcademyTech;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AcademyTechConf.AcademyTechLevelConf;
import com.camelgames.doomsdayserver.configs.AcademyTechConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AcademyTechService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OpenServerActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserTaskService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

public class AcademyOperator extends BuildingOperator {
    private void checkCondition(UserInfo userInfo, int gid, int level) {
        LoggerService.debug("user %d upgrade tech %d to level %d", userInfo.getId(), gid, level);
        AcademyTech tech = AcademyTechService.instance.getAcademyTech(userInfo.getId());
        AcademyTechLevelConf lvConf = AcademyTechConfManager.getInstance().getAcademyTechLevelConf(gid, level);
        Assertion.isTrue(tech.getLevel(gid) == level - 1, RPCErrorType.ErrorDataError, "user %d gid %d current level %d, upgrade level %d", userInfo.getId(), gid, tech.getLevel(gid), level);

        boolean preTechOk = lvConf.getPreTechs().isEmpty();

        for (Reward reward : lvConf.getPreTechs()) {
            if (tech.getLevel(reward.getId()) >= reward.getLevel()) {
                preTechOk = true;
                break;
            }
        }
        Assertion.isTrue(preTechOk, RPCErrorType.ErrorDataError, "user %d gid %d upgrade level %d", userInfo.getId(), gid, level);

        for (Reward reward : lvConf.getPreBuildings()) {
            List<Building> buildings = CityService.instance.getBuildings(userInfo, reward.getId());
            boolean ok = false;
            for (Building building : buildings) {
                if (building.getLevel() >= reward.getLevel()) {
                    ok = true;
                    break;
                }
            }
            Assertion.isTrue(ok, RPCErrorType.ErrorDataError, "user %d tech[%d , %d] pre building [%d] not enough %d", userInfo.getId(), gid, level, reward.getId(), reward.getLevel());
        }
    }

    @Override
    protected Building doProduce(List<BuildingProduction> newProdList, boolean directComplete, boolean useMojo, Long syncEquipId) {
        BuildingProduction bp = newProdList.get(0);
        int techGid = bp.getProductionType();
        int techLevel = bp.getProductionCount();

        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        AcademyTechLevelConf lvConf = AcademyTechConfManager.getInstance().getAcademyTechLevelConf(techGid, techLevel);
        checkCondition(user, techGid, techLevel);

        int useTime = lvConf.getNeedTime();
        float timeOff = CityService.instance.getUserEffectValue(user, TechEffectType.researchSpeed) / ConstantConfig.base_percent_value;
        useTime = (int) (useTime / (1 + timeOff));
        building.clearProduction();
        building.addProduction(techGid, techLevel);
        building.setCanRequestHelp(true);
        CityService.instance.update(building);
        List<Reward> cost = new ArrayList<Reward>(lvConf.getResearchCost());
        doProduceCommon(user, useTime, cost, directComplete, useMojo);

        addHarvestTechLog(techGid, techLevel, "prod");
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.StartUpgradeTech, techGid,techLevel);
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.StartUpgradeTechForGuide, techGid,techLevel);
        
        return building;
    }

    @Override
    protected void doHarvestProduce() {
        UserInfo uInfo = AccountService.instance.getUserInfo(building.getUserId());
        int oldWallHpEffect = CityService.instance.getUserEffectValue(uInfo, TechEffectType.wallHpLimit);

        BuildingProduction bp = building.getProduction().get(0);
        int techGid = bp.getProductionType();
        int techLevel = bp.getProductionCount();
        building.setStatus(GameEnums.BuildingStatus.idle);
        CityService.instance.update(building);
        AcademyTechService.instance.finishResearch(uInfo, techGid, techLevel);
        CommonResponse.getMessage(building.getUserId()).setHarvestData(building.getId(), Lists.newArrayList(techGid, techLevel));
        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);
        UserTaskService.instance.recordResourceProductionByUpgradeAcademyTech(uInfo.getId(), techGid, techLevel);

        addHarvestTechLog(techGid, techLevel, "harv");

        UserDailyTaskService.instance.record(uInfo, DailyTaskType.UpgradeAcademyTech, UserDailyTaskLog.DefaultTimes);

        int newWallHpEffect = CityService.instance.getUserEffectValue(uInfo, TechEffectType.wallHpLimit);
        if (newWallHpEffect > oldWallHpEffect) {
            WallService.instance.recoverHp(uInfo.getId(), newWallHpEffect - oldWallHpEffect);
        }
        OpenServerActivityService.instance.recordGatherResourceStarTroopQueue(building.getUserId());
        UserStageTaskService.instance.recordStageTask(uInfo.getId(), StageTaskType.ActiveAcademyTech, 0);
    }

    @Override
    public void cancelProduce() {
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        BuildingProduction bp = building.getProduction().get(0);
        int techGid = bp.getProductionType();
        int techLevel = bp.getProductionCount();
        AcademyTechLevelConf lvConf = AcademyTechConfManager.getInstance().getAcademyTechLevelConf(techGid, techLevel);
        List<Reward> cost = new ArrayList<Reward>(lvConf.getResearchCost());
        RewardService.getInstance().giveRewardByOff(user, cost, ConstantConfig.return_reward_off);
        building.clearProduction();
        building.setStatus(GameEnums.BuildingStatus.idle);
        CityService.instance.update(building);
        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);
    }

    public void addHarvestTechLog(int gid, int level, String desc) {
        try {
            RewardLog log = new RewardLog(gid, level, 0, String.valueOf(building.getId()), String.valueOf(building.getLevel()), desc);
            log.setLogName("academy_tech");
            RequestContext.addRewardLog(building.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add finish academy_tech log error");
        }
    }

}
