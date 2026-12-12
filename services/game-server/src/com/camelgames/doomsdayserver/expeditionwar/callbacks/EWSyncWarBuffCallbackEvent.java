package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.List;
import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncWarBuff;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWUpdateUserData;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * TODO 跨服远征
 */
public class EWSyncWarBuffCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWSyncWarBuff.Response> clazz = RPCEWSyncWarBuff.Response.class;

    private RPCEWSyncWarBuff.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWSyncWarBuff.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWSyncWarBuff-res:" + response);
        if (this.response.success) {
            List<Long> expeditionWarUsers = AccountExtService.instance.queryExpeditionWarUserList();
            for (long userId : expeditionWarUsers) {
                ViewEWUpdateUserData userData = new ViewEWUpdateUserData();
                userData.buffList = this.response.buffs;
                this.sendUpdateUserMsg(userId, userData, 0);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
