package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUnWearDiamond {

    @MessageAction(action = RPCAction.unwearDiamond)
    public static class Request extends RequestMessage {
        @MessageField(name = "e_id")
        public Long equipId;

        @MessageField(name = "pos")
        public Integer pos;
    }

}
