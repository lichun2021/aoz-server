package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCCrossKingdomWarLogin {
    @MessageAction(action = RPCAction.crossKingdomWarLogin)
    public static class Request extends CrossRequestMessage {
        
    }
}
