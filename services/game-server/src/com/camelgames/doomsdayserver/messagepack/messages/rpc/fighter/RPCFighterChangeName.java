package com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCFighterChangeName {

    @MessageAction(action = RPCAction.fighterChangeName)
    public static class Request extends RequestMessage {
        @MessageField(name = "name")
        public String name;
        @MessageField(name = "id")
        public long id;
    }
}
