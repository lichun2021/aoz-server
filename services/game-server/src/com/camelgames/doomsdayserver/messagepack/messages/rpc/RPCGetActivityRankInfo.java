package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetActivityRankInfo {


    @MessageAction(action = RPCAction.getActivityRankInfo)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "list", comments = "是否是大循环活动总排名")
        public boolean rankList;
        
        @MessageField(name = "act_id", comments = "活动id")
        public Integer activityId;

        @MessageField(name = "sub_id", comments = "大循环子活动id，如果不需要子活动排名直接传0")
        public Integer subActivityId;
        
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getActivityRankInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r", comments = "大循环总排名数据")
        public List<MessageBase> ranks = Lists.newArrayList();

        @MessageField(name = "sr", comments = "大循环子活动排名数据")
        public List<MessageBase> subRanks = Lists.newArrayList();
        
        @MessageField(name = "s", comments = "本人总排名情况")
        public MessageBase selfRank;

        @MessageField(name = "ss", comments = "本人子活动排名情况")
        public MessageBase selfSubRank;
        @MessageField(name = "t")
        public Integer time;
    }


}
