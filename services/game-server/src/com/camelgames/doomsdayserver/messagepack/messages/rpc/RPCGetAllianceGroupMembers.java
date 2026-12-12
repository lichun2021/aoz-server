package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceGroup;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceGroupMembers {

    @MessageAction(action = RPCAction.getAllianceGroupMembers)
    public static class Request extends RequestMessage {
        @MessageField(name = "group_id")
        public Long groupId;
    }

    @MessageAction(action = RPCAction.getAllianceGroupMembers)
    public static class Response extends ResponseMessage {
        @MessageField(name = "group")
        public ViewAllianceGroup group;
    }

}
