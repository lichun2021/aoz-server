package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCSurpriseBoxJumpLog {

    @MessageAction(action = RPCAction.surpriseBoxJumpLog)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.surpriseBoxJumpLog)
    public static class Response extends ResponseMessage {

    }
}
