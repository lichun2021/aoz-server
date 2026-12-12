package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishStealRecord;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishStealRecord {
    
    @MessageAction(action = RPCAction.catchFishStealRecord)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.catchFishStealRecord)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r_l")
        public List<ViewCatchFishStealRecord> recordList;
    }
}
