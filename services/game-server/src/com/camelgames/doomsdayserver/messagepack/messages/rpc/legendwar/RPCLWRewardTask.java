package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWTask;
import com.google.common.collect.Lists;

public class RPCLWRewardTask {

    @MessageAction(action = RPCAction.lwRewardTask, comments = "蛮荒-领取奖励")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "lwid", client = false, comments = "蛮荒warId")
        public Long legendWarId;

        @MessageField(name = "lws", client = false, comments = "蛮荒阶段状态")
        public Integer legendWarStatus;
    }

    @MessageAction(action = RPCAction.lwRewardTask)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

        @MessageField(name = "tl")
        public Integer timeLeft;

        @MessageField(name = "t")
        public ViewLWTask task;

        @MessageField(name = "gs", client = false)
        public List<Integer> gs = Lists.newArrayList();

        @MessageField(name = "ls", client = false)
        public List<Integer> ls = Lists.newArrayList();

        @MessageField(name = "c", client = false)
        public Long coupons;

        @MessageField(name = "inn_req", client = false)
        public RPCLWRewardTask.Request innerReq;

        @MessageField(name = "tn", client = false)
        public Integer taskNum;
    }

}
