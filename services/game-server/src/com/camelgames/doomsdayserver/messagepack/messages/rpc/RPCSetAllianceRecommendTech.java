package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetAllianceRecommendTech {

    @MessageAction(action = RPCAction.setAllianceRecommendTech)
    public static class Request extends RequestMessage {
        @MessageField(name = "r_tech")
        public Integer recommendTech;
    }

}
