package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingTaskType;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarLog;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.allianceBountyTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWHealHospital;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.utils.RewardUtil;

import java.util.List;

public class SWHealHospitalCallbackEvent extends SWCallbackEvent {
    public static Class<RPCSWHealHospital.Response> clazz = RPCSWHealHospital.Response.class;

    private RPCSWHealHospital.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWHealHospital.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWHealHospital-res:" + response);
        if (this.response.success) {
            UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
            List<Reward> costItems = RewardUtil.fromList(this.response.innerReq.costs);
            SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
            for (Reward r : costItems) {
                int costMojo = ItemService.instance.costItemOrMojo(user.getId(), r.getId(), r.getLevel(), r.getCount(), ActivityType.SurvivalWar, SurvivalWarLog.healHospital);
            }
            this.sendUpdateUserMsg(this.response.userId, this.response.userData, this.response.sid);
            if (this.response.realmTaskSpeedUpTime != null) {
                UserRealmTaskService.instance.recordLog(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
                AllianceBountyActivityManager.instance.recordBounty(this.response.userId, allianceBountyTaskType.healingSpeedUp.id(), this.response.realmTaskSpeedUpTime / 60);
                EmergencyTrainingActivityService.instance.recordTask(this.response.userId, EmergencyTrainingTaskType.healingSpeedUp, this.response.realmTaskSpeedUpTime / 60);
//                UserLongTermGoalService.instance.recordLog(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
//                UserOpenRealmTaskService.instance.recordLog(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
                //黑五加速
                ConnectLineActivityService.instance.recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP.id(), this.response.realmTaskSpeedUpTime / 60);
                BigHitActivityService.instance.recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP.id(), this.response.realmTaskSpeedUpTime / 60);
                //新手活动合集
                AcClActivityService.instance.recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP.id(), this.response.realmTaskSpeedUpTime / 60);
                BuildActivityService.instance.recordTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
                ActivityService.instance.recordAnniCakeTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
                UraniumWishCardActivityService.instance.recordTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
                SurpriseBoxService.getInstance().recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
                ExpeditionWarPrepareService.instance.recordPrepareTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
            }
            if (this.response.realmTaskHealSoldier != null) {
//                UserRealmTaskService.instance.recordHealTroopList(this.response.userId, this.response.realmTaskHealSoldier);
//                UserLongTermGoalService.instance.recordHealTroopList(this.response.userId, this.response.realmTaskHealSoldier);
//                UserOpenRealmTaskService.instance.recordHealTroopList(this.response.userId, this.response.realmTaskHealSoldier);
//                int population = WarriorConfManager.getInstance().getWarriorPopulation(GameUtility.convertIntListToMap(this.response.realmTaskHealSoldier));
//                SurvivalWarService.instance.recordHealSoldiersLog(user.getId(), 0, 0, 0, war.getStatus().id(), String.valueOf(this.response.inS3Protection), String.valueOf(population));
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }
}
