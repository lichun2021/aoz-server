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

public class RPCGetLabaActivityData {

    @MessageAction(action = RPCAction.getUserLabaData)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "act_id")
        public long activityId;

        @MessageField(name = "groupId", client = false)
        public Long groupId;

        @MessageField(name = "v_u", client = false)
        public ViewLegendUserInfo viewUser;

        @MessageField(name = "v_a", client = false)
        public ViewLegendAlliInfo viewAlli;

    }

    @MessageAction(action = RPCAction.getUserLabaData)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "dpmc")
        public int dayPlayMaxCount;// 每天最大次数
        @MessageField(name = "m")
        public int payMojo;// 单次抽奖消耗，mojo
        @MessageField(name = "gid")
        public int gid;// 单次消耗道具
        @MessageField(name = "pc")
        public int payCount;// 单次消耗抽奖券
        @MessageField(name = "ol")
        public int openLevel;// 开放等级    
        @MessageField(name = "pool")
        public List<Reward> pool = Lists.newArrayList();
        
        @MessageField(name = "poolgs", client = false)
        public List<Integer> poolGS = Lists.newArrayList();

        @MessageField(name = "ud")
        public ViewLabaUserData userData;

        @MessageField(name = "inner_req", client = false)
        public RPCGetLabaActivityData.Request innerReq;
        
        @MessageField(name = "show", comments="跨服拉霸的概率公示")
        public String probShow;

        @MessageField(name = "stage_r", comments = "拉霸累计次数阶段奖励")
        public List<RPCPhase3.ViewLabaTimesStage> stageRewards = Lists.newArrayList();

        @MessageField(name = "curr_pt", comments = "拉霸当前累计抽奖次数")
        public Integer curPlayTimes;

        @MessageField(name = "next_pt", comments = "拉霸下一个阶段所需抽奖次数")
        public Integer nextPlayTimes;
    }
}
