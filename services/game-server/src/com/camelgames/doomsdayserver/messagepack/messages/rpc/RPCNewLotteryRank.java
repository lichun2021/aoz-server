package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCNewLotteryRank {
    @MessageAction(action = RPCAction.newLotteryRank)
    public static class Request extends RequestMessage {
        @MessageField(name = "aid", comments = "")
        public long activityId;
    }
    
    @MessageAction(action = RPCAction.newLotteryRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "lo_rk", comments = "本服排行榜")
        public List<MessageBase> localRanks;
        
        @MessageField(name = "lo_s", comments = "玩家在本服排行榜的位置，没有则返回null")
        public MessageBase selfLocalRank;
        
        @MessageField(name = "cr_rk", comments = "跨服排行榜")
        public List<MessageBase> crossRanks;
        
        @MessageField(name = "cr_s", comments = "玩家在跨服排行榜的位置，没有则返回null")
        public MessageBase selfCrossRank;
        
        @MessageField(name = "t", comments = "最近一次刷新时间")
        public Long refreshTime;
        
        @MessageField(name = "lo_m", comments = "本服榜上榜所需的最低次数")
        public int localBoardMin;
    }
}
