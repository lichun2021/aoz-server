package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.GameEnums.AllianceRelationOperationType;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceRelationshipOperation {

    @MessageAction(action = RPCAction.allianceRelationshipOperation)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public Long id;
        @MessageField(name = "op_t")
        public AllianceRelationOperationType operationType;
    }

}
