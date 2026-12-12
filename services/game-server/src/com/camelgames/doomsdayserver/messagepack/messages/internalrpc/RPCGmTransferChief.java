package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmTransferChief {

    @MessageAction(action = RPCAction.gmTransferChief, comments = "Gmt转移盟主", internal = true)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "uids", comments = "盟主Id,新盟主UID,盟主Id,新盟主UID")
        public String userIds = "";
    }
}
