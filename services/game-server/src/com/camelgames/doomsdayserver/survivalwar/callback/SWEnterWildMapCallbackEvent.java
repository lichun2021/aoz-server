package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;

public class SWEnterWildMapCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWEnterWildMap.Response> clazz = RPCSWEnterWildMap.Response.class;

    private RPCSWEnterWildMap.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWEnterWildMap.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWEnterWildMap-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            CommonResponse.updateUserSimpleView(userId);
            if (this.response.troops != null) {
                CommonResponse.getUpdate(userId).troops = this.response.troops;
            }
            if (this.response.allianceBattles != null) {
                CommonResponse.getUpdate(userId).allianceBattles = this.response.allianceBattles;
            }
            if (this.response.watcher != null) {
                CommonResponse.getUpdate(userId).watcher = this.response.watcher;
            }
            if (this.response.warId != null && this.response.alliNodeId != null) {
                AccountExtService.instance.updateSurvivalWar(userId, this.response.warId, this.response.alliNodeId);
            }
            SurvivalWarService.instance.updateItem(this.response.userId);
            sendUpdateUserMsg(this.response.userId, this.response.userData, this.response.sid);
            this.commitToSend(userId, this.response);
            if (this.response.mapData != null) {
                RPCSWSyncMapData.Response s = new RPCSWSyncMapData.Response();
                s.mapData = this.response.mapData;
                s.sid = 0;
                s.success = true;
                this.commitToSend(userId, s);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
