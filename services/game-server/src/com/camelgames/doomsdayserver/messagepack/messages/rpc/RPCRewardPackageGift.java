package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPackageGift;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRewardPackageGift {

    @MessageAction(action = RPCAction.rewardPackageGift)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public List<Long> ids;
    }

    @MessageAction(action = RPCAction.rewardPackageGift)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rewards")
        public List<Reward> rewards = Lists.newArrayList();
        @MessageField(name = "gifts")
        public List<ViewPackageGift> gifts = Lists.newArrayList();
    }

}
