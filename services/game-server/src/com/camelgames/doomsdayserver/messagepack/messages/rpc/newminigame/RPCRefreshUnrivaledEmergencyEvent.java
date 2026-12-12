package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRefreshUnrivaledEmergencyEvent {

    @MessageAction(action = RPCAction.refreshUnrivaledEmergencyEvent)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.refreshUnrivaledEmergencyEvent)
    public static class Response extends ResponseMessage {

        @MessageField(name = "e_s")
        public int eventStatus;

        @MessageField(name = "n_r_t")
        public Long nextRefreshTime;

        @MessageField(name = "c_e_id")
        public Integer currentEventId;
    }
}
