package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCForceTranslateBattleChatComment {
    @MessageAction(action = RPCAction.forceTranslateBattleChatComment)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "cid", client = false)
        public long chatId;
    }
}
