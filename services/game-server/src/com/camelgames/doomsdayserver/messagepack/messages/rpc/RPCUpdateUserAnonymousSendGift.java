package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateUserAnonymousSendGift {

    @MessageAction(action = RPCAction.updateAnonymousSendGift)
    public static class Request extends RequestMessage {
        @MessageField(name = "an")
        public int anonymous;//1 为匿名
    }

}
