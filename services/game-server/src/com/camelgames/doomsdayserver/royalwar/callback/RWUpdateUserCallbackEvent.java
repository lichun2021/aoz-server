package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWUpdateUserData;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

public class RWUpdateUserCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWUpdateUserData.Response> clazz = RPCRWUpdateUserData.Response.class;

    private RPCRWUpdateUserData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWUpdateUserData.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCRWUpdateUserData-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCRWUpdateUserData.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
