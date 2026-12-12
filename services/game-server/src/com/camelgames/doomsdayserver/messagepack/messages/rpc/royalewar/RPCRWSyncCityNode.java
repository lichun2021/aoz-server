package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWSyncCityNode {

    @MessageAction(action = RPCAction.rwSyncCityNode, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "x", client = false)
        public int x;
        @MessageField(name = "y", client = false)
        public int y;
        @MessageField(name = "w", client = false)
        public long warId;
        @MessageField(name = "b_f", client = false)
        public int battleField;
    }

}
