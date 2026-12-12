package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWExit;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.MapNode;

public class RWExitCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWExit.Response> clazz = RPCRWExit.Response.class;

    private RPCRWExit.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWExit.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWExit-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            AccountExtService.instance.leaveRoyalWar(userId);

            UserInfo user = AccountService.instance.getUserInfo(userId);

            response.commonResponse.getUpdate().userInfo = ViewService.instance.createSimplestUserInfoView(userId, false);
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
}
