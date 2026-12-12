package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCRemoveNewTips {

    @MessageAction(action = RPCAction.removeNewTips)
    public static class Request extends RequestMessage {

        @MessageField(name = "id")
        public Long activityId;

        @MessageField(name = "r_ids")
        public List<Integer> removeIds;

        @MessageField(name = "pa")
        public Integer param; // 送花活动有两种,做个区分 1:charm 2:mileStone

    }

    @MessageAction(action = RPCAction.removeNewTips)
    public static class Response extends ResponseMessage {

    }
}
