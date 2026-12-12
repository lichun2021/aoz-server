package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCBuyAllianceStoreItem {

    @MessageAction(action = RPCAction.buyAllianceStoreItem)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public int gid;
        @MessageField(name = "lv")
        public int level;
        @MessageField(name = "c")
        public int count;
        @MessageField(name = "st")
        public int storeType;
    }

    @MessageAction(action = RPCAction.buyAllianceStoreItem)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s")
        public Long score;
    }

}
