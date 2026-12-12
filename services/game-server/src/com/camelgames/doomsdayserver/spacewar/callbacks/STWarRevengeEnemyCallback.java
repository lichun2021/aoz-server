package com.camelgames.doomsdayserver.spacewar.callbacks;

import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarRevengeEnemy;
import com.camelgames.doomsdayserver.service.LoggerService;


public class STWarRevengeEnemyCallback extends STWarCallbackEvent {

    public static Class<RPCSTWarRevengeEnemy.Response> clazz = RPCSTWarRevengeEnemy.Response.class;

    private RPCSTWarRevengeEnemy.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSTWarRevengeEnemy.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCSTWarRevengeEnemy-res:" + response);
        this.commitToSend(this.response);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

}
