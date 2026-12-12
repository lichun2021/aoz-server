package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAppointmentAlliBattle {

    @MessageAction(action = RPCAction.appointmentAlliBattle)
    public static class Request extends RequestMessage {
        @MessageField(name = "wid")
        public Long warId;
        @MessageField(name = "a")
        public Boolean appointment;
    }

}
