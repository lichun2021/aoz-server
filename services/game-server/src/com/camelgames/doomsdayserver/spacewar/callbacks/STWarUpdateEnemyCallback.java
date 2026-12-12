package com.camelgames.doomsdayserver.spacewar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarUpdateEnemy;


public class STWarUpdateEnemyCallback extends STWarCallbackEvent {

    public static Class<RPCSTWarUpdateEnemy.Response> clazz = RPCSTWarUpdateEnemy.Response.class;

    private RPCSTWarUpdateEnemy.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSTWarUpdateEnemy.Response) message;
    }

    @Override
    public void exec() {

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
