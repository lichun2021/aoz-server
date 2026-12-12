package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCFifthAnniversaryGiveFlowerClearRecord {

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerClearRecord)
    public static class Request extends RequestMessage {

        @MessageField(name = "id")
        public List<Long> ids;
    }

    @MessageAction(action = RPCAction.fifthAnniversaryGiveFlowerClearRecord)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t_s")
        public List<Integer> tips;
    }
}
