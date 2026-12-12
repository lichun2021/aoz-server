package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.google.common.collect.Lists;

public class RPCTakeWeekCardDailyReward {

    @MessageAction(action = RPCAction.takeWeekCardDailyReward, comments = "福利VIP月卡每日奖励领取")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.takeWeekCardDailyReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "hd")
        public List<Reward> harvestData = Lists.newArrayList();
    }

}
