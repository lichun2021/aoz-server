package com.camelgames.doomsdayserver.messagepack.messages.rpc.minigame;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewMiniGameTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRewardMiniGame {
    @MessageAction(action = RPCAction.rewardMiniGame)
    public static class Request extends RequestMessage {

        @MessageField(name = "box_id", comments = "宝箱")
        public Integer boxId;
    }

    @MessageAction(action = RPCAction.rewardMiniGame)
    public static class Response extends ResponseMessage {

        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

        @MessageField(name = "t")
        public List<ViewMiniGameTask> tasks = Lists.newArrayList();

    }
}