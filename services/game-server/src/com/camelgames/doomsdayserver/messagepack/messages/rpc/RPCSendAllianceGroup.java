package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSendAllianceGroup {

    @MessageAction(action = RPCAction.sendAllianceGroup)
    public static class Request extends RequestMessage {
        @MessageField(name = "group_id")
        public Long groupId;
        @MessageField(name = "msg")
        public String msg;
        @MessageField(name = "at_uid")
        public Long atUserId;
    }

}
