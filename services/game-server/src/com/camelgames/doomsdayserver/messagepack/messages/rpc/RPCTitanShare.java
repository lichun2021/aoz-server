package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTitanShare {
    @MessageAction(action = RPCAction.titanShare)
    public static class Request extends RequestMessage {
    	@MessageField(name = "world")
    	public Boolean world;
        @MessageField(name = "type", required = true)
        public int type;
        @MessageField(name = "equip_gid")
        public int equipGid;
    }

}
