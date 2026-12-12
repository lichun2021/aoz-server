package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSuperCarnivalSeizeHallSetAttack {

    @MessageAction(action = RPCAction.superCarnivalSeizeHallSetAttack)
    public static class Request extends RequestMessage {
        @MessageField(name = "a_t")
        public int attackTime; // 0-23
    }

    @MessageAction(action = RPCAction.superCarnivalSeizeHallSetAttack)
    public static class Response extends ResponseMessage {
        @MessageField(name = "a_t")
        public int attackTime;
    }
}
