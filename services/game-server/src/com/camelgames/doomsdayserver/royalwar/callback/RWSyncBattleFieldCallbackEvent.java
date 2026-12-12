package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncBattleField;
import com.camelgames.doomsdayserver.service.LoggerService;

public class RWSyncBattleFieldCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWSyncBattleField.Response> clazz = RPCRWSyncBattleField.Response.class;

    private RPCRWSyncBattleField.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWSyncBattleField.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWSyncBattleField-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.innerReq.userId, this.response);
        }
    }
}
