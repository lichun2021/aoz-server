package com.camelgames.doomsdayserver.messagepack.messages.rpc.fighter;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCFighterAddXp {

    @MessageAction(action = RPCAction.fighterAddXp)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public long id;

        @MessageField(name = "its")
        public List<Integer> items;

    }
}
