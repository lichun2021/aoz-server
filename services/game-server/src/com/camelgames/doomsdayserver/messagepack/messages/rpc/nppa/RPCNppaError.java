package com.camelgames.doomsdayserver.messagepack.messages.rpc.nppa;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCNppaError {

    @MessageAction(action = RPCAction.nppaError, internal = true)
    public static class Response extends CrossResponseMessage {

    }
}
