package com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUnrivaledEmergencyEvent;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUnrivaledEmergencyReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRewardUnrivaledEmergencyEvent {

    @MessageAction(action = RPCAction.rewardUnrivaledEmergencyEvent)
    public static class Request extends RequestMessage {
        @MessageField(name = "t")
        public int type; // 1:领事件奖励 2:领事件累计奖励

        @MessageField(name = "p")
        public int param; // 事件id或者事件累计奖励数量
    }

    @MessageAction(action = RPCAction.rewardUnrivaledEmergencyEvent)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s_r")
        public List<Reward> showRewards;

        @MessageField(name = "e_s")
        public int eventStatus;

        @MessageField(name = "n_r_t")
        public Long nextRefreshTime;

        @MessageField(name = "a_e")
        public List<ViewUnrivaledEmergencyEvent> allEvents = Lists.newArrayList();

        @MessageField(name = "a_r")
        public List<ViewUnrivaledEmergencyReward> allRewards = Lists.newArrayList();
    }
}
