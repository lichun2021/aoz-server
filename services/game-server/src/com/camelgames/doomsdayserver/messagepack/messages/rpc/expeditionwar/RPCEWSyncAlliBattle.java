package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCEWSyncAlliBattle {

    @MessageAction(action = RPCAction.ewSyncAlliBattle, internal = true)
    public static class Response extends CrossResponseMessage {

    }

}
