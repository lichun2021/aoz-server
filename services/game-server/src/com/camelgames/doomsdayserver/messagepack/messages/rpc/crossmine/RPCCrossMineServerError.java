package com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCCrossMineServerError {

    @MessageAction(action = RPCAction.cmServerError, internal = true)
    public static class Response extends CrossResponseMessage {

    }
}
