package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWStartMarch;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;

import java.util.List;

public class SWStartMarchCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWStartMarch.Response> clazz = RPCSWStartMarch.Response.class;

    private RPCSWStartMarch.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWStartMarch.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCSWStartMarch-res:" + response);
        long userId = this.response.userId;
        if (response.success) {
            List<Integer> items = response.innerReq.itemGids;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (items != null && !items.isEmpty()) {
                SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
                for (Integer itemGid : items) {
                    SurvivalWarService.instance.payItem(response.innerReq.warId, user, itemGid, 1);
                }
            }
        }
        this.commitToSend(userId, this.response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
