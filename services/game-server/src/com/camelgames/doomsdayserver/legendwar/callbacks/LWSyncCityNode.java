package com.camelgames.doomsdayserver.legendwar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncCityNode;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LWSyncCityNode extends LWCallbackEvent {

    public static Class<RPCLWSyncCityNode.Response> clazz = RPCLWSyncCityNode.Response.class;

    private RPCLWSyncCityNode.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWSyncCityNode.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWSyncCityNode-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            int x = this.response.x;
            int y = this.response.y;
            AccountExtService.instance.updateLegendWar(userId, this.response.warId, x, y);

            CommonResponse.updateUserSimpleView(userId);
            CommonResponse.getUpdate(userId).setPosition(x, y);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
