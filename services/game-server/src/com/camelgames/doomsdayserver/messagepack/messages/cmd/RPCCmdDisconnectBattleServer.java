package com.camelgames.doomsdayserver.messagepack.messages.cmd;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCmdDisconnectBattleServer {

    @MessageAction(action = RPCAction.cmdDisconnectBattleServer)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public int battleServerId;
    }

    @MessageAction(action = RPCAction.cmdDisconnectBattleServer)
    public static class Response extends ResponseMessage {

    }
}
