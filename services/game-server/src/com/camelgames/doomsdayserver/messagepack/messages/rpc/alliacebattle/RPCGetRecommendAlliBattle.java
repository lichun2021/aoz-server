package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliBattleLive;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetRecommendAlliBattle {

    @MessageAction(action = RPCAction.getRecommendAlliBattle)
    public static class Request extends RequestMessage {

        @MessageField(name = "app")
        public Integer appointment; // 1:预约 0:推荐

    }

    @MessageAction(action = RPCAction.getRecommendAlliBattle)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public List<ViewAlliBattleLive> lives = Lists.newArrayList();
    }

}
