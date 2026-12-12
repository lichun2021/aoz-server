package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWLeave;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.MapNode;

/**
 * TODO 跨服远征
 */
public class EWLeaveCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWLeave.Response> clazz = RPCEWLeave.Response.class;

    private RPCEWLeave.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWLeave.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWLeave-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;

            AccountExtService.instance.updateExpeditionWar(userId, 0, 0, 0);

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
