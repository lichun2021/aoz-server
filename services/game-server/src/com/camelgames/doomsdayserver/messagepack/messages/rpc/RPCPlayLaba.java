package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLabaUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCPlayLaba {
    @MessageAction(action = RPCAction.playLaba)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "u_m")
        public boolean useMojo;
        @MessageField(name = "act_id")
        public long activityId;

        @MessageField(name = "groupId", client = false)
        public Long groupId;
        @MessageField(name = "v_u", client = false)
        public ViewLegendUserInfo viewUser;

        @MessageField(name = "v_a", client = false)
        public ViewLegendAlliInfo viewAlli;
        @MessageField(name = "mojo", client = false)
        public Integer mojo;
        @MessageField(name = "itemCnt", client = false)
        public Integer itemCnt;
    }

    @MessageAction(action = RPCAction.playLaba)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "rwd")
        public Reward reward;
        @MessageField(name = "rc")
        public int reward_count;    
        @MessageField(name = "ud")
        public ViewLabaUserData userData;

        @MessageField(name = "inner_req", client = false)
        public RPCPlayLaba.Request innerReq;

        @MessageField(name = "v1", client = false)
        public String tickerValue1;
        @MessageField(name = "v2", client = false)
        public Integer tickerValue2;

        @MessageField(name = "v3", client = false)
        public List<Integer> crossLabaCost = Lists.newArrayList();
        @MessageField(name = "v4", client = false)
        public List<Integer> crossLabaReward = Lists.newArrayList();
        @MessageField(name = "v5", client = false)
        public List<Integer> rewardGS = Lists.newArrayList();

        @MessageField(name = "stage_r", comments = "拉霸累计次数阶段奖励")
        public List<RPCPhase3.ViewLabaTimesStage> stageRewards = Lists.newArrayList();

        @MessageField(name = "curr_pt", comments = "拉霸当前累计抽奖次数")
        public Integer curPlayTimes;

        @MessageField(name = "next_pt", comments = "拉霸下一个阶段所需抽奖次数")
        public Integer nextPlayTimes;

    }

}
