package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWHealHospital;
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
import com.camelgames.doomsdayserver.utils.RewardUtil;

import java.util.List;

public class LWHealHospitalCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWHealHospital.Response> clazz = RPCLWHealHospital.Response.class;

    private RPCLWHealHospital.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWHealHospital.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWHealHospital-res:" + response);
        if (this.response.success) {
            UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
            List<Reward> costItems = RewardUtil.fromList(this.response.innerReq.costs);
            for (Reward r : costItems) {
                int costMojo = ItemService.instance.costItemOrMojo(user.getId(), r.getId(), r.getLevel(), r.getCount());
                LegendWarService.instance.recordLog(user.getId(), r.getId(), r.getLevel(), r.getCount());
                LegendWarService.instance.recordUseItemLog(user.getId(), r.getId(), r.getLevel(), r.getCount(), costMojo, 0, "hospital_heal");
            }
            this.sendUpdateUserMsg(this.response.userId, this.response.userData, this.response.sid);
            if (this.response.realmTaskSpeedUpTime != null) {
                UserRealmTaskService.instance.recordLog(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
                AllianceBountyActivityManager.instance.recordBounty(this.response.userId, GameEnums.allianceBountyTaskType.healingSpeedUp.id(), this.response.realmTaskSpeedUpTime / 60);
                EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.healingSpeedUp, this.response.realmTaskSpeedUpTime / 60);
//                UserLongTermGoalService.instance.recordLog(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
//                UserOpenRealmTaskService.instance.recordLog(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
                //黑五加速
                ConnectLineActivityService.instance.recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP.id(), this.response.realmTaskSpeedUpTime / 60);
                BigHitActivityService.instance.recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP.id(), this.response.realmTaskSpeedUpTime / 60);
                //新手活动合集
                AcClActivityService.instance.recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP.id(), this.response.realmTaskSpeedUpTime / 60);
                BuildActivityService.instance.recordTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
                UraniumWishCardActivityService.instance.recordTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
                ActivityService.instance.recordAnniCakeTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
                SurpriseBoxService.getInstance().recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
                ExpeditionWarPrepareService.instance.recordPrepareTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
            }
            if (this.response.realmTaskHealSoldier != null) {
//                UserRealmTaskService.instance.recordHealTroopList(this.response.userId, this.response.realmTaskHealSoldier);
//                UserLongTermGoalService.instance.recordHealTroopList(this.response.userId, this.response.realmTaskHealSoldier);
//                UserOpenRealmTaskService.instance.recordHealTroopList(this.response.userId, this.response.realmTaskHealSoldier);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
