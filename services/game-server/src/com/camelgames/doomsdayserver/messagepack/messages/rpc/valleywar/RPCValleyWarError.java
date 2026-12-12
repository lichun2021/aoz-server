package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCValleyWarError {

    @MessageAction(action = RPCAction.valleyWarError, internal = true)
    public static class Response extends CrossResponseMessage {

    }
}
