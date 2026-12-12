package com.camelgames.doomsdayserver.legendwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCEWSyncAlliBattle {

    @MessageAction(action = RPCAction.ewSyncAlliBattle, internal = true)
    public static class Response extends CrossResponseMessage {

    }

}
