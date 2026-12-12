package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCNewLotteryBox {
    @MessageAction(action = RPCAction.newLotteryBox)
    public static class Request extends RequestMessage {
        @MessageField(name = "aid", comments = "活动id")
        public Long activityId;
        
        @MessageField(name = "idx", comments = "宝箱index, 0起始")
        public Integer boxIndex;
    }
    
    @MessageAction(action = RPCAction.newLotteryBox)
    public static class Response extends ResponseMessage {
        @MessageField(name = "st", comments = "领取后状态，0=未满足条件不能领取，1=满足条件未领取，2=已领取")
        public Integer status;
    }
}
