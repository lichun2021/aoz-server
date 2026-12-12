package com.camelgames.doomsdayserver.crossmine.callbacks;

import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCRobMineNode;

public class RobMineNodeEvent extends CrossMineCallbackEvent {

    public static Class<RPCRobMineNode.Response> clazz = RPCRobMineNode.Response.class;

    private RPCRobMineNode.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRobMineNode.Response) message;
    }

    @Override
    public void exec() {
        CrossMineLocalService.instance.processRobMineNodeResponse(this.response);
        if (!response.isDefenderMessage()) {
            this.commitToSend(this.response);
        }
    }
}
