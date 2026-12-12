package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCRWSyncAlliBattle {

    @MessageAction(action = RPCAction.rwSyncAlliBattle, internal = true)
    public static class Response extends CrossResponseMessage {

    }

}
