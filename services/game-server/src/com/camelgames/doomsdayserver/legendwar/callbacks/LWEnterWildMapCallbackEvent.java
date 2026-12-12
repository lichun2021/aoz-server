package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.legendwar.LegendService;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarItemInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWEnterWildMap;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LWEnterWildMapCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWEnterWildMap.Response> clazz = RPCLWEnterWildMap.Response.class;

    private RPCLWEnterWildMap.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWEnterWildMap.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWEnterWildMap-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            CommonResponse.updateUserSimpleView(userId);
            if (this.response.troops != null) {
                CommonResponse.getUpdate(userId).troops = this.response.troops;
            }
            if (this.response.rallyTroops != null) {
                CommonResponse.getUpdate(userId).rallyTroops = this.response.rallyTroops;
            }
            if (this.response.allianceBattles != null) {
                CommonResponse.getUpdate(userId).allianceBattles = this.response.allianceBattles;
            }
            if (this.response.watcher != null) {
                CommonResponse.getUpdate(userId).watcher = this.response.watcher;
            }
            if (this.response.innerReq.enterData != null && this.response.innerReq.enterData.warId != null && this.response.x != null && this.response.y != null) {
                AccountExtService.instance.updateLegendWar(userId, this.response.innerReq.enterData.warId, this.response.x, this.response.y);
            }

            LegendWarItemInfo info = LegendService.instance.findItemInfo(userId, this.response.innerReq.enterData.warId);
            if (info != null) {
                this.response.userData.itemInfos = GameUtility.convertMapToIntList(info.getItemBuy());
            }
            sendUpdateUserMsg(this.response.userId, this.response.userData, this.response.sid);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
