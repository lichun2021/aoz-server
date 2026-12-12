package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCGetTeamRacingHangUpRwd {

    @MessageAction(action = RPCAction.getTeamRacingHangUpReward, comments = "赛车-获取挂机收益")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.getTeamRacingHangUpReward)
    public static class Response extends ResponseMessage {

        @MessageField(name = "csr", comments = "客户端弹板奖励")
        public List<Reward> clientShowRewards = Lists.newArrayList();

        @MessageField(name = "huc", comments = "当前挂机收益")
        public int hangUpCur;

        @MessageField(name = "tl", comments = "下次挂机倒计时, -1不展示,>=0表示剩余时间")
        public int hangUpTimeLeft;

        @MessageField(name = "fc", comments = "当前道具数量")
        public Integer goodsCount;


    }

}
