package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.cross.manager.ProtectManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCJoinAlliBattle;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleFlagService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class JoinAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCJoinAlliBattle.Response> clazz = RPCJoinAlliBattle.Response.class;

    private RPCJoinAlliBattle.Response response;

    @Override
    public void exec() {
//        if (this.response.empireWarId != null) {
//            commitToSend(this.response);
//            return;
//        }
        if (this.response.userId != null && this.response.userId > 0 && this.response.success) {
            commitToSend(this.response);

            WorldUser user = WorldUserManager.getInstance().get(this.response.userId);
            AlliBattleFlagService.instance.createUserFlag(this.response.warId, this.response.userId, user.getAllianceId());

            AlliBattleService.instance.tryPushAlliBattleUserData(this.response.userId);
            ProtectManager.protect(this.response.warId, this.response.userId);

            TroopService.instance.addMarchLog(user.getId(), "join_alli_battle", 0, 0);
//            logTransferTime(response);
//            OpDailyService.instance.logEvent(user.getId(), OpDailyEventType.alliBattle, 1);
            UserInfo userInfo = AccountService.instance.getUserInfo(user.getId());
            if(userInfo != null){
                BattlePassService.instance.asynRecord(userInfo, BattlePassTaskType.AllianceSettle, 1);
            }
        } else {
            commitToSend(this.response);
        }
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCJoinAlliBattle.Response) message;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
