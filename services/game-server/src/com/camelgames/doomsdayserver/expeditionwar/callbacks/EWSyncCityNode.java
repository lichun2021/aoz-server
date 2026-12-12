package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncCityNode;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;

/**
 * TODO 跨服远征
 */
public class EWSyncCityNode extends EWCallbackEvent {

    public static Class<RPCEWSyncCityNode.Response> clazz = RPCEWSyncCityNode.Response.class;

    private RPCEWSyncCityNode.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWSyncCityNode.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWSyncCityNode-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            int x = this.response.x;
            int y = this.response.y;
            AccountExtService.instance.updateExpeditionWar(userId, this.response.warId, x, y);

            CommonResponse.updateUserSimpleView(userId);
            CommonResponse.getUpdate(userId).setPosition(x, y);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
