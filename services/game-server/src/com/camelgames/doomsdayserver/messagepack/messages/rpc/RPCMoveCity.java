package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCMoveCity {

    @MessageAction(action = RPCAction.moveCity)
    public static class Request extends RequestMessage {
        @MessageField(name = "x", required = true)
        public int x;
        @MessageField(name = "y", required = true)
        public int y;
        @MessageField(name = "mojo", required = true)
        public boolean useMojo;
        @MessageField(name = "server_id", order = 0)
        public Integer serverId;
        @MessageField(name = "is_territory", required = true)
        public Boolean isTerritory;
    }

}
