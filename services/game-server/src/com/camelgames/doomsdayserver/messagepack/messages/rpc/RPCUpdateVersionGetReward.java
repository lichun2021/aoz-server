package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUpdateVersionGetReward {

    @MessageAction(action = RPCAction.updateVersionGetRewards)
    public static class Request extends RequestMessage {
        
    }
    
    @MessageAction(action = RPCAction.updateVersionGetRewards)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s", comments = "0是未升级 1是升级未领奖 2是已领奖")
        public int state;
    }
}
