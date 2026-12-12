package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWLeave;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.MapNode;

public class RWLeaveCallbackEvent extends RWCallbackEvent {
    public static Class<RPCRWLeave.Response> clazz = RPCRWLeave.Response.class;

    private RPCRWLeave.Response response;


    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWLeave.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWLeave-res:" + response);
        long userId = this.response.userId;
        if (this.response.success) {
            AccountExtService.instance.afkRoyalWar(userId);

            UserInfo user = AccountService.instance.getUserInfo(userId);

            response.commonResponse.getUpdate().userInfo = ViewService.instance.createSimplestUserInfoView(userId, false);
            response.commonResponse.getUpdate().setPosition(MapNode.idToX(user.getCityNodeId()), MapNode.idToY(user.getCityNodeId()));
            if (user.hasAlliance()) {
                response.commonResponse.getCreate().allianceBattles = AllianceBattleManager.getInstance().createAllianceBattleViewList(user);
            }
            response.commonResponse.getUpdate().reinforced = 0;
            response.commonResponse.getDelete().allianceBattles = this.response.clearAlliBattleTroopIds;
            response.commonResponse.getDelete().watcher = this.response.clearWatcherTroopIds;
        }
        this.commitToSend(userId, response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }
}
