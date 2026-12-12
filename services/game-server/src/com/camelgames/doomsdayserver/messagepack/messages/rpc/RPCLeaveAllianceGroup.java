package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCLeaveAllianceGroup {

    @MessageAction(action = RPCAction.leaveAllianceGroup)
    public static class Request extends RequestMessage {
        @MessageField(name = "group_id")
        public Long groupId;
    }

}
