package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCEWVoid {

    @MessageAction(action = RPCAction.ewVoid, internal = true)
    public static class Response extends CrossResponseMessage {

    }
}
