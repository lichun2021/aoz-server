package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetAllianceFlagIconBox {

    @MessageAction(action = RPCAction.setAllianceFlagIconBox)
    public static class Request extends RequestMessage {
        @MessageField(name = "flag_c")
        public Integer flagColor;
        @MessageField(name = "flag_e")
        public Integer flagEffect;
        @MessageField(name = "sync")
        public Boolean needSync;
    }

}
