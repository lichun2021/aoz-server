package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCFinishUnrivaledMonthlyTutorial {

    @MessageAction(action = RPCAction.finishUnrivaledMonthlyTutorial)
    public static class Request extends RequestMessage {

    }
}
