package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWItemEffect {

    @MessageAction(action = RPCAction.rwItemEffect)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "x")
        public int x;
        @MessageField(name = "y")
        public int y;
        @MessageField(name = "i_gid")
        public int itemGid;
    }
 
}
