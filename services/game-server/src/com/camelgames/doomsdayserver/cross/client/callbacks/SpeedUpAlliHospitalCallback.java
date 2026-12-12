package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpeedUpAlliHospital;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class SpeedUpAlliHospitalCallback extends CrossCallbackEvent {

    public static Class<RPCSpeedUpAlliHospital.Response> clazz = RPCSpeedUpAlliHospital.Response.class;

    private RPCSpeedUpAlliHospital.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSpeedUpAlliHospital.Response) message;
    }

    @Override
    public void exec() {
//        if (this.response.empireWarId != null) {
//            UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
//            RewardService.getInstance().pay(user, this.response.empireWarCosts);
//            commitToSend(this.response);
//            return;
//        }
        if (this.response.userId != null && this.response.userId > 0 && this.response.success) {
            long userId = response.userId;
            WorldMessageManager.instance.send(userId, this.response);

            // 扣除资源
            UserInfo user = AccountService.instance.getUserInfo(userId);
            RewardService.getInstance().pay(user, RewardUtil.fromList(this.response.cost));

            AlliBattleService.instance.tryPushAlliBattleUserData(this.response.userId);
            logTransferTime(response);
        } else {
            commitToSend(this.response);
        }
        
        if (this.response.userId != null && this.response.userId > 0 && this.response.realmTaskSpeedUpTime != null) {
            UserRealmTaskService.instance.recordLog(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
            AllianceBountyActivityManager.instance.recordBounty(this.response.userId, GameEnums.allianceBountyTaskType.healingSpeedUp.id(), this.response.realmTaskSpeedUpTime / 60);
            EmergencyTrainingActivityService.instance.recordTask(this.response.userId, GameEnums.EmergencyTrainingTaskType.healingSpeedUp, this.response.realmTaskSpeedUpTime / 60);
            BuildActivityService.instance.recordTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
            UraniumWishCardActivityService.instance.recordTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
            ConnectLineActivityService.instance.recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP.id(), this.response.realmTaskSpeedUpTime / 60);
            BigHitActivityService.instance.recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP.id(), this.response.realmTaskSpeedUpTime / 60);
            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP.id(), this.response.realmTaskSpeedUpTime / 60);
            ActivityService.instance.recordAnniCakeTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
            SurpriseBoxService.getInstance().recordTaskProgress(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
            ExpeditionWarPrepareService.instance.recordPrepareTask(this.response.userId, TaskTypeEnum.SPEED_UP, this.response.realmTaskSpeedUpTime / 60);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
