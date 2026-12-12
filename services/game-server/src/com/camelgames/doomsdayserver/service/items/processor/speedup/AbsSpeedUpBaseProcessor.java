package com.camelgames.doomsdayserver.service.items.processor.speedup;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.rpc.RPCErrorType;

public abstract class AbsSpeedUpBaseProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        long id = Long.valueOf(params[0].toString());
        check(user, id);
        int itemTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getEffectValue1();
        Building building = CityService.instance.getBuildingById(user, id);
        Assertion.isTrue(building.getGid() != GlobalType.cityRedFarm.id(), RPCErrorType.ErrorDataError, "building red farm not allow to use speed up item");
        int realCount = 0;
        for (int i = 1; i <= count; i++) {
            realCount = i;
            if (realCount * itemTime >= building.getTimeLeft()) {
                break;
            }
        }
        Assertion.isFalse(count > realCount, RPCErrorType.ErrorDataError, "speed up item count error, user %d, building %d", user.getId(), building.getGid());
        
        if (building.isProducing()) {
            if (gid == GlobalType.itemSpeedUp.id()) {
                if (GlobalType.isRecruitBuilding(building.getGid())) {
                    AllianceBountyActivityManager.instance.recordBounty(userId, GameEnums.allianceBountyTaskType.recruitmentSpeedUp.id(), realCount * itemTime / 60);
                    EmergencyTrainingActivityService.instance.recordTask(userId, GameEnums.EmergencyTrainingTaskType.recruitmentSpeedUp, realCount * itemTime / 60);
                }
                else if (GlobalType.isResearchBuilding(building.getGid())) {
                    AllianceBountyActivityManager.instance.recordBounty(userId, GameEnums.allianceBountyTaskType.researchSpeedUp.id(), realCount * itemTime / 60);
                    EmergencyTrainingActivityService.instance.recordTask(userId, GameEnums.EmergencyTrainingTaskType.researchSpeedUp, realCount * itemTime / 60);
                }
                else if (GlobalType.isHospitalBuilding(building.getGid())) {
                    AllianceBountyActivityManager.instance.recordBounty(userId, GameEnums.allianceBountyTaskType.healingSpeedUp.id(), realCount * itemTime / 60);
                    EmergencyTrainingActivityService.instance.recordTask(userId, GameEnums.EmergencyTrainingTaskType.healingSpeedUp, realCount * itemTime / 60);
                }
            }
            else if (gid == GlobalType.itemCureSpeedUp.id()) {
                AllianceBountyActivityManager.instance.recordBounty(userId, GameEnums.allianceBountyTaskType.healingSpeedUp.id(), realCount * itemTime / 60);
                EmergencyTrainingActivityService.instance.recordTask(userId, GameEnums.EmergencyTrainingTaskType.healingSpeedUp, realCount * itemTime / 60);
            } else if (gid == GlobalType.itemRecruitSpeedup.id()) {
                AllianceBountyActivityManager.instance.recordBounty(userId, GameEnums.allianceBountyTaskType.recruitmentSpeedUp.id(), realCount * itemTime / 60);
                EmergencyTrainingActivityService.instance.recordTask(userId, GameEnums.EmergencyTrainingTaskType.recruitmentSpeedUp, realCount * itemTime / 60);
            } else if (gid == GlobalType.itemResearchSpeedup.id()) {
                AllianceBountyActivityManager.instance.recordBounty(userId, GameEnums.allianceBountyTaskType.researchSpeedUp.id(), realCount * itemTime / 60);
                EmergencyTrainingActivityService.instance.recordTask(userId, GameEnums.EmergencyTrainingTaskType.researchSpeedUp, realCount * itemTime / 60);
            }
        } else {
            AllianceBountyActivityManager.instance.recordBounty(userId, GameEnums.allianceBountyTaskType.buildingSpeedUp.id(), realCount * itemTime / 60);
            EmergencyTrainingActivityService.instance.recordTask(userId, GameEnums.EmergencyTrainingTaskType.buildingSpeedUp, realCount * itemTime / 60);
        }

        //黑五加速
        ConnectLineActivityService.instance.recordTaskProgress(userId, TaskTypeEnum.SPEED_UP.id(), realCount * itemTime / 60);
        BigHitActivityService.instance.recordTaskProgress(userId, TaskTypeEnum.SPEED_UP.id(), realCount * itemTime / 60);

        //新手活动合集
        AcClActivityService.instance.recordTaskProgress(userId, TaskTypeEnum.SPEED_UP.id(), realCount * itemTime / 60);
        BuildActivityService.instance.recordTask(userId, TaskTypeEnum.SPEED_UP, realCount * itemTime / 60);
        ActivityService.instance.recordAnniCakeTask(userId, TaskTypeEnum.SPEED_UP, realCount * itemTime / 60);

        CityService.instance.speedUpBuilding(user, id, realCount * itemTime);
        UserRealmTaskService.instance.recordLog(userId, RealmTaskType.SpeedUp, realCount * itemTime / 60);
        UraniumWishCardActivityService.instance.recordTask(userId, TaskTypeEnum.SPEED_UP, realCount * itemTime / 60);
        SurpriseBoxService.getInstance().recordTaskProgress(userId, TaskTypeEnum.SPEED_UP, realCount * itemTime / 60);
        ExpeditionWarPrepareService.instance.recordPrepareTask(userId, TaskTypeEnum.SPEED_UP, realCount * itemTime / 60);
//        UserStageTaskService.instance.recordStageTask(userId, StageTaskType.UserSpeedUp, count);
        Integer speedUpMinutes = new Integer(realCount * itemTime / 60);
        return speedUpMinutes;
    }

    protected abstract void check(UserInfo user, long id);

}
