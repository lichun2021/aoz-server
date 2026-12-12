package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSync {
    @MessageAction(action = RPCAction.sync)
    public static class Request extends RequestMessage {
        @MessageField(name = "tids")
        public List<Long> troopIds;
        @MessageField(name = "bids")
        public List<Long> buildingIds;

        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.sync)
    public static class Response extends ResponseMessage {
        @MessageField(name = "csuid", client = false)
        public Long crossSyncUserId;
    }
}
