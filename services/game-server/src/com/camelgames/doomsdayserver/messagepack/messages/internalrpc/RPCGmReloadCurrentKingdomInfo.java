package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCGmReloadCurrentKingdomInfo {

    @MessageAction(action = RPCAction.gmReloadCurrentKingdomInfo, internal = true)
    public static class Request extends RequestMessage {
    }

}
