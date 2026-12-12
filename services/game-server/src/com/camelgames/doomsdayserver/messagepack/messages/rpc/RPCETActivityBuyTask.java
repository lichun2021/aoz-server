package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCETActivityBuyTask {

    @MessageAction(action = RPCAction.etActivityBuyTask)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.etActivityBuyTask)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t_r_c", comments = "今日可领取任务数量")
        public Integer taskRemainingCount;
        @MessageField(name = "t_c_b", comments = "今日可购买任务数量")
        public Integer taskCanBuyCount;
        @MessageField(name = "c", comments = "下次购买的消耗")
        public Integer cost;
    }
}
