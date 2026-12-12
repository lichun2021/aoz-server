package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLottery10Pool;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDoLottery10Op {

    @MessageAction(action = RPCAction.doLottery10Op)
    public static class Request extends RequestMessage {

        @MessageField(name = "activity_id")
        public Long activityId;

        @MessageField(name = "op_t")
        public Integer opType;  // 0:查询 1:抽奖(钻石) 2:刷新 3:抽奖(道具) 4:10连抽 现在只支持道具不支持黄金了

    }

    @MessageAction(action = RPCAction.doLottery10Op)
    public static class Response extends ResponseMessage {

        @MessageField(name = "r_m")
        public int refreshMojo; // -1:达到每日最大刷新次数 0:免费 >0:消耗钻石

        @MessageField(name = "t_l")
        public long timeLeft;

        @MessageField(name = "c_c")
        public int curCount;

        @MessageField(name = "l_c")
        public Reward lotteryCost;

        @MessageField(name = "l_m")
        public int lotteryMojo;

        @MessageField(name = "p")
        public List<Reward> pools = Lists.newArrayList();

        @MessageField(name = "j")
        public List<String> jumpIds = Lists.newArrayList();

        @MessageField(name = "r_r")
        public List<Reward> retReward = Lists.newArrayList();

        @MessageField(name = "f_r")
        public Integer freeRefresh;

        @MessageField(name = "c_r")
        public Integer curRefresh;

        @MessageField(name = "m_r")
        public Integer maxRefresh;

        @MessageField(name = "m_l")
        public Integer maxLottery;

        @MessageField(name = "c_l")
        public Integer curLottery;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "p_l")
        public List<ViewLottery10Pool> poolList = Lists.newArrayList();
        
        @MessageField(name = "c_id")
        public Integer connectEventId;

    }

}
