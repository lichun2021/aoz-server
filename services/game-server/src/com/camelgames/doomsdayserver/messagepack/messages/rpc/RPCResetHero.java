package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCResetHero {
    @MessageAction(action = RPCAction.resetHero)
    public static class Request extends RequestMessage {
        @MessageField(name = "h",required = true)
        public int heroGid;
    }

}
