package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncCityNode;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

import java.util.UUID;

public class RWSyncCityNodeCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWSyncCityNode.Response> clazz = RPCRWSyncCityNode.Response.class;

    private RPCRWSyncCityNode.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWSyncCityNode.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWSyncCityNode-res:" + response);
        if (this.response.success) {
            long userId = this.response.userId;
            int x = this.response.x;
            int y = this.response.y;
            AccountExtService.instance.updateRoyalWar(userId, this.response.warId,this.response.battleField, x, y);

            CommonResponse.updateUserSimpleView(userId);
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu.isJoinRoyalWar()) {
                CommonResponse.getUpdate(userId).setPosition(x, y);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
