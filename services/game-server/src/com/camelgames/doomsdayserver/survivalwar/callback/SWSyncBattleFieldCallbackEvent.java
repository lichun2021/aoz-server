package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncBattleField;
import com.camelgames.doomsdayserver.service.LoggerService;

public class SWSyncBattleFieldCallbackEvent extends SWCallbackEvent {
    
    public static Class<RPCSWSyncBattleField.Response> clazz = RPCSWSyncBattleField.Response.class;
    private RPCSWSyncBattleField.Response response;
    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWSyncBattleField.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("SWSyncBattleFieldCallbackEvent-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.innerReq.userId, this.response);
        }
    }
}
