package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWUpdateUserData;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.survialwar.SurvialPressureTest;

public class LWUpdateUserCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWUpdateUserData.Response> clazz = RPCLWUpdateUserData.Response.class;

    private RPCLWUpdateUserData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWUpdateUserData.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWUpdateUserData-res:" + response);
        if (this.response.success) {
            this.commitToSend(this.response.userId, this.response);
//            SurvialPressureTest.addMsg(this.response.userId, this.response.users, "RPCLWUpdateUserData.Response");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
