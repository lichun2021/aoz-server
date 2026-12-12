package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarFirstJoin;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWEnterWildMap;
import com.camelgames.doomsdayserver.royalwar.RoyalService;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.view.ViewUserSimple;

public class RWEnterWildMapCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWEnterWildMap.Response> clazz = RPCRWEnterWildMap.Response.class;

    private RPCRWEnterWildMap.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWEnterWildMap.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWEnterWildMap-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            if (this.response.troops != null) {
                CommonResponse.getUpdate(userId).troops = this.response.troops;
            }
            if (this.response.allianceBattles != null) {
                CommonResponse.getUpdate(userId).allianceBattles = this.response.allianceBattles;
            }
            if (this.response.watcher != null) {
                CommonResponse.getUpdate(userId).watcher = this.response.watcher;
            }
            if (this.response.innerReq.enterData != null && this.response.innerReq.enterData.warId != null && this.response.x != null && this.response.y != null && this.response.battleField != null) {
                AccountExtService.instance.updateRoyalWar(userId, this.response.innerReq.enterData.warId, this.response.battleField, this.response.x, this.response.y);
                RoyalWarFirstJoin firstJoin = RoyalService.instance.findFirstJoin(this.response.innerReq.enterData.warId, userId);
                if (firstJoin != null && firstJoin.getMapSuperUserEndTime() > 0) {
                    this.response.mapSuperUserEndTime = firstJoin.getMapSuperUserEndTime();
                }
            }
            AccountExtService.instance.joinRoyalWar(userId);
            RoyalService.instance.updateRoyalItem(this.response.userId);
            CommonResponse.updateUserSimpleView(userId);
            this.response.commonResponse.getUpdate().setPosition(this.response.x, this.response.y);
            RoyalWar war = RoyalWarService.instance.getCurrentWar();
            if (war != null) {
                this.response.commonResponse.getUpdate().userInfo = new ViewUserSimple();
                this.response.commonResponse.getUpdate().userInfo.serverId = war.getBattleServerId();
            }



            this.commitToSend(userId, this.response);
        }
    }
}
