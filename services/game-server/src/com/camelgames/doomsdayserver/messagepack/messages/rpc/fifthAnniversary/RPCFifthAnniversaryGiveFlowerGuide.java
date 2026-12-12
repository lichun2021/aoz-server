package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCFifthAnniversaryGiveFlowerGuide {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerGuide)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerGuide)
    public static class Response extends ResponseMessage {


    }
}
