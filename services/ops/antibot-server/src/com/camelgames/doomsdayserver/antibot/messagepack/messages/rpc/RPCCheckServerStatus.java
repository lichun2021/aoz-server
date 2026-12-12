package com.camelgames.doomsdayserver.antibot.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

public class RPCCheckServerStatus {
    @MessageAction(action = RPCAction.checkServerStatus, internal = true)
    public static class Request extends BaseRequestMessage {

    }

    @MessageAction(action = RPCAction.checkServerStatus, internal = true)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "success")
        public boolean statusOK;
        @MessageField(name = "gsid")
        public Integer gameServerId;
    }
}
