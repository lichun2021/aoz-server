package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWLeave;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;

public class SWLeaveCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWLeave.Response> clazz = RPCSWLeave.Response.class;

    private RPCSWLeave.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWLeave.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSurvivalWarLeave-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;

            AccountExtService.instance.updateSurvivalWar(userId, 0, 0);

            UserInfo user = AccountService.instance.getUserInfo(userId);

            response.commonResponse.getUpdate().userInfo = ViewService.instance.createUserInfoView(userId);
            if (user.hasAlliance()) {
                response.commonResponse.getCreate().allianceBattles = AllianceBattleManager.getInstance().createAllianceBattleViewList(user);
            }
            response.commonResponse.getUpdate().reinforced = 0;
            this.commitToSend(userId, response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
