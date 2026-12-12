package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCWearEquip {

    @MessageAction(action = RPCAction.wearEquip)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public List<Long> id;

        @MessageField(name = "ce")
        public Boolean clearEquip;
    }

}
