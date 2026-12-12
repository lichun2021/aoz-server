package com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFighterShare {

    @MessageAction(action = RPCAction.fighterShare)
    public static class Request extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;
        @MessageField(name = "id")
        public long id;
    }
}
