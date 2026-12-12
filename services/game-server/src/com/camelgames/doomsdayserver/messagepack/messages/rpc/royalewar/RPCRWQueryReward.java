package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWStageReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRWQueryReward {
    @MessageAction(action = RPCAction.rwQueryReward)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.rwQueryReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r_r")
        public List<ActivityRankReward> rankRewards = Lists.newArrayList();
        @MessageField(name = "s_r")
        public List<ViewRWStageReward> stageRewards = Lists.newArrayList();
        @MessageField(name = "c_s")
        public int citySkinGid;
        @MessageField(name = "c_s_r")
        public int citySkinRank;
    }
}
