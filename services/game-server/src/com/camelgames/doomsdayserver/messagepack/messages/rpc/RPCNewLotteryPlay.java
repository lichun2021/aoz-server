package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.configs.NewLotteryActivityPoolConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCNewLotteryPlay {
    @MessageAction(action = RPCAction.newLotteryPlay)
    public static class Request extends RequestMessage {
        @MessageField(name = "aid")
        public Long activityId;
        
        @MessageField(name = "cnt", comments = "抽奖次数，抽1次或5次")
        public int drawTimes;
    }
    
    @MessageAction(action = RPCAction.newLotteryPlay)
    public static class Response extends ResponseMessage {    
        @MessageField(name = "cnt", comments = "累计抽奖次数")
        public int totalTimes;
        
        @MessageField(name = "f_t", comments = "免费次数")
        public int freeTimes;
        
        @MessageField(name = "lk", comments = "幸运值")
        public int luck;
        
        @MessageField(name = "r_s", comments = "宝箱的领取情况，0=未达到, 1=已达到未领取, 2=已领取")
        public List<Integer> boxRewardStatus;
        
        @MessageField(name = "rwd", comments = "抽到的奖品")
        public List<NewLotteryActivityPoolConf> rewards;
        
        @MessageField(name = "rec", comments = "最近中大奖的记录")
        public List<MessageBase> bigRewardRecord;
    }
}
