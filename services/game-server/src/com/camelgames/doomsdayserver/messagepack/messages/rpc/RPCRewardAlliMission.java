package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRewardAlliMission {

    @MessageAction(action = RPCAction.rewardAlliMission)
    public static class Request extends RequestMessage {

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "ind")
        public Integer index;

    }

    @MessageAction(action = RPCAction.rewardAlliMission)
    public static class Response extends ResponseMessage {

        @MessageField(name = "r")
        public List<Reward> rewards = Lists.newArrayList();

    }

}
