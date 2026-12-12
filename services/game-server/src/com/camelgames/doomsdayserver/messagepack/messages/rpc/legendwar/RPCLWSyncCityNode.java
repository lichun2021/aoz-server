package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCLWSyncCityNode {

    @MessageAction(action = RPCAction.lwSyncCityNode, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "x", client = false)
        public int x;
        @MessageField(name = "y", client = false)
        public int y;
        @MessageField(name = "w", client = false)
        public long warId;
    }

}
