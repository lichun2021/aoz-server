package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateZombieSoliderDefence {

    @MessageAction(action = RPCAction.updateZombieSoliderDefence)
    public static class Request extends RequestMessage {
        /**
         * 僵尸兵是否参与守城
         */
        @MessageField(name = "defence")
        public Integer defence;
    }

}
