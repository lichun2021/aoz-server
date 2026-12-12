package com.camelgames.doomsdayserver.crossmine.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCAdjustMineNode;

public class AdjustMineNodeEvent extends CrossMineCallbackEvent {

    public static Class<RPCAdjustMineNode.Response> clazz = RPCAdjustMineNode.Response.class;

    private RPCAdjustMineNode.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCAdjustMineNode.Response) message;
    }

    @Override
    public void exec() {
        this.commitToSend(this.response);
    }
}
