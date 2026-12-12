package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCRWError {
    @MessageAction(action = RPCAction.rwError, internal = true)
    public static class Response extends CrossResponseMessage {

    }
}
