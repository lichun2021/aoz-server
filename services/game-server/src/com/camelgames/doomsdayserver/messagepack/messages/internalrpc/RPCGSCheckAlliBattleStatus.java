package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGSCheckAlliBattleStatus {
    @MessageAction(action = RPCAction.checkAlliBattleServerStatus, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "bid")
        public Integer battleServerId;

    }

    @MessageAction(action = RPCAction.checkAlliBattleServerStatus, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "success")
        public boolean statusOK;
    }

}
