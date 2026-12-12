package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWLeave;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.MapNode;

public class LWLeaveCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWLeave.Response> clazz = RPCLWLeave.Response.class;

    private RPCLWLeave.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWLeave.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWLeave-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;

            AccountExtService.instance.updateLegendWar(userId, 0, 0, 0);

            UserInfo user = AccountService.instance.getUserInfo(userId);

            response.commonResponse.getUpdate().userInfo = ViewService.instance.createUserInfoView(userId);
            response.commonResponse.getUpdate().setPosition(MapNode.idToX(user.getCityNodeId()), MapNode.idToY(user.getCityNodeId()));
            if (user.hasAlliance()) {
                response.commonResponse.getCreate().allianceBattles = AllianceBattleManager.getInstance().createAllianceBattleViewList(user);
            }
            response.commonResponse.getUpdate().reinforced = 0;
            response.commonResponse.getDelete().allianceBattles = this.response.clearAlliBattleTroopIds;
            response.commonResponse.getDelete().watcher = this.response.clearWatcherTroopIds;
            this.commitToSend(userId, response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
