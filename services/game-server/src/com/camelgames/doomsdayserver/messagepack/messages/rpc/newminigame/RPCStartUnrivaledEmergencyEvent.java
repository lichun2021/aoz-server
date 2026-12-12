package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCStartUnrivaledEmergencyEvent {

    @MessageAction(action = RPCAction.startUnrivaledEmergencyEvent)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.startUnrivaledEmergencyEvent)
    public static class Response extends ResponseMessage {

    }
}
