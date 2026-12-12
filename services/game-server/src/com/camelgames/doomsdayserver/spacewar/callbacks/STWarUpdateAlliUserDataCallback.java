package com.camelgames.doomsdayserver.spacewar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarUpdateAlliUserData;


public class STWarUpdateAlliUserDataCallback extends STWarCallbackEvent {

    public static Class<RPCSTWarUpdateAlliUserData.Response> clazz = RPCSTWarUpdateAlliUserData.Response.class;

    private RPCSTWarUpdateAlliUserData.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSTWarUpdateAlliUserData.Response) message;
    }

    @Override
    public void exec() {
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
