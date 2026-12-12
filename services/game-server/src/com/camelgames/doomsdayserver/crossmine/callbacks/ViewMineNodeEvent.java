package com.camelgames.doomsdayserver.crossmine.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCViewMineNode;

public class ViewMineNodeEvent extends CrossMineCallbackEvent {

    public static Class<RPCViewMineNode.Response> clazz = RPCViewMineNode.Response.class;

    private RPCViewMineNode.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCViewMineNode.Response) message;
    }

    @Override
    public void exec() {
        this.commitToSend(this.response);
    }
}
