package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishPrintRankCache {

    @MessageAction(action = RPCAction.catchFishPrintRankCacheTest, internal = true)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "group", client = false)
        public int group;
        @MessageField(name = "aid", client = false)
        public long aid;
        @MessageField(name = "topN", client = false)
        public int topN;
    }
}
