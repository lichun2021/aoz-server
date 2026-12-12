package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateZombieStoryStep {

    @MessageAction(action = RPCAction.updateZombieStoryStep)
    public static class Request extends RequestMessage {
        /**
         * 宝宝剧情
         */
        @MessageField(name = "step")
        public Integer step;
    }

}
