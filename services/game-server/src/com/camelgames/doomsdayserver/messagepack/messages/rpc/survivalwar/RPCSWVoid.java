package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCSWVoid {
    @MessageAction(action = RPCAction.swVoid, internal = true)
    public static class Response extends CrossResponseMessage {

    }
}
