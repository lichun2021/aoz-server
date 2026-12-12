package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckAllianceName {

    @MessageAction(action = RPCAction.isCheckAllianceName)
    public static class Request extends RequestMessage {
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "s_name")
        public String shortName;
    }

    @MessageAction(action = RPCAction.isCheckAllianceName)
    public static class Response extends ResponseMessage {
        @MessageField(name = "u_name")
        public Boolean nameOk;
        @MessageField(name = "u_s_name")
        public Boolean shortNameOk;
    }
}
