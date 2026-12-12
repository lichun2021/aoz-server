package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCLWVoid {

    @MessageAction(action = RPCAction.lwVoid, internal = true)
    public static class Response extends CrossResponseMessage {

    }
}
