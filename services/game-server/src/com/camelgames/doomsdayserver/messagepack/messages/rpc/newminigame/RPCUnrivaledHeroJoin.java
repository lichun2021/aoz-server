package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCUnrivaledHeroJoin {
    @MessageAction(action = RPCAction.unrivaledHeroJoin)
    public static class Request extends RequestMessage {
        @MessageField(name = "h")
        public List<Integer> heroes;
    }
}
