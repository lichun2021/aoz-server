package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWish;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRewardWish {

    @MessageAction(action = RPCAction.rewardWish)
    public static class Request extends RequestMessage {
        @MessageField(name = "l")
        public Integer level;
    }

    @MessageAction(action = RPCAction.rewardWish)
    public static class Response extends ResponseMessage {
        @MessageField(name = "w")
        public ViewWish wish;
        @MessageField(name = "r")
        public Integer reward;
    }

}
