package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetRelationship {

    @MessageAction(action = RPCAction.setRelationship)
    public static class Request extends RequestMessage {
        @MessageField(name = "tid")
        public Long targetAllianceId;

        @MessageField(name = "r")
        public Integer relation;
    }

}
