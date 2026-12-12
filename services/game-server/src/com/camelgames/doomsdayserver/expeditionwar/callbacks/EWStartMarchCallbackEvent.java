package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.List;
import java.util.UUID;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWStartMarch;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;

/**
 * TODO 跨服远征
 */
public class EWStartMarchCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWStartMarch.Response> clazz = RPCEWStartMarch.Response.class;

    private RPCEWStartMarch.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWStartMarch.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWStartMarch-res:" + response);
        if (response.success) {
            List<Integer> items = response.innerReq.itemGids;
            long userId = this.response.userId;
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (items != null && !items.isEmpty()) {
                SurvivalWar war = SurvivalWarService.instance.getCurrentWar(user.getId());
                for (Integer itemGid : items) {
                    ExpeditionWarService.instance.payItem(response.innerReq.warId, user, itemGid, 1);
                }
            }
        }
        this.commitToSend(this.response.userId, this.response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
