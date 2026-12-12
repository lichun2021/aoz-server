package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckAllianceGroupName {

    @MessageAction(action = RPCAction.checkAllianceGroupName)
    public static class Request extends RequestMessage {
        @MessageField(name = "name")
        public String name;
    }

    @MessageAction(action = RPCAction.checkAllianceGroupName)
    public static class Response extends ResponseMessage {
        @MessageField(name = "ok")
        public Boolean nameOk;
    }

}
