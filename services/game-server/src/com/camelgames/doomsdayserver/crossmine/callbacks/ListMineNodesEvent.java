package com.camelgames.doomsdayserver.crossmine.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCListMineNodes;

public class ListMineNodesEvent extends CrossMineCallbackEvent {

    public static Class<RPCListMineNodes.Response> clazz = RPCListMineNodes.Response.class;

    private RPCListMineNodes.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCListMineNodes.Response) message;
    }

    @Override
    public void exec() {
        this.commitToSend(this.response);
    }
}
