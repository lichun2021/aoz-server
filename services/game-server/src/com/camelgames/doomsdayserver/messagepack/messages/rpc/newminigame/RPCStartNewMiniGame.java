package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCStartNewMiniGame {

    @MessageAction(action = RPCAction.startNewMiniGame, comments = "开始新小游戏")
    public static class Request extends RequestMessage {
        @MessageField(name = "t", comments = "第几关")
        public int task;
    }

    @MessageAction(action = RPCAction.startNewMiniGame)
    public static class Response extends ResponseMessage {
        @MessageField(name = "fi", comments = "已参与的关卡")
        public List<Integer> finished = Lists.newArrayList();

        @MessageField(name = "pa", comments = "已通关的关卡")
        public List<Integer> passed = Lists.newArrayList();

        @MessageField(name = "re", comments = "已领奖的关卡")
        public List<Integer> rewarded = Lists.newArrayList();

        @MessageField(name = "o_u_e", comments = "是否开启紧急事件")
        public Boolean openUnrivaledEvent;

        @MessageField(name = "e_s", comments = "紧急事件状态，同")
        public Integer eventStatus;

        @MessageField(name = "s_u_e_t", comments = "是否展示紧急事件红点")
        public Boolean showUnrivaledEventTip;

        @MessageField(name = "tip", comments = "需要显示红点的关卡")
        public List<Integer> tips = Lists.newArrayList();
    }
}
