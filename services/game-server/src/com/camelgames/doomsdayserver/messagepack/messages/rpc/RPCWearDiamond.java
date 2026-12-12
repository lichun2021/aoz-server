package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCWearDiamond {

    @MessageAction(action = RPCAction.wearDiamond)
    public static class Request extends RequestMessage {
        @MessageField(name = "e_id")
        public Long equipId;

        @MessageField(name = "d_id")
        public Long diamondId;
        
        @MessageField(name = "pos")
        public Integer pos;
    }

}
