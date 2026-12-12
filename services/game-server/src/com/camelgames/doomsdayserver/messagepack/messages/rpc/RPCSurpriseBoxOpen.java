package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCSurpriseBoxOpen {

    @MessageAction(action = RPCAction.surpriseBoxOpen)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.surpriseBoxOpen)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s_r")
        public List<Reward> showReward;

        @MessageField(name = "p_g")
        public boolean popGate;
    }
}
