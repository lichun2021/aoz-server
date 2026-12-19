package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCPopRecordHeroSkin {

    @MessageAction(action = RPCAction.popRecordHeroSkin)
    public static class Request extends RequestMessage {
        @MessageField(name = "p_id")
        public int popId;
    }

    @MessageAction(action = RPCAction.popRecordHeroSkin)
    public static class Response extends ResponseMessage {
        @MessageField(name = "p_id")
        public int popId;
    }
}
