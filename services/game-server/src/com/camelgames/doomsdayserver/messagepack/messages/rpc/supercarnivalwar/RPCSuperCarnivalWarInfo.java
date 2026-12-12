package com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityScorePoint;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarSimpleInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalRobAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalWarHospital;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSuperCarnivalWarInfo {

    @MessageAction(action = RPCAction.superCarnivalWarInfo, comments = "跨服激战-主要板子数据")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.superCarnivalWarInfo)
    public static class Response extends ResponseMessage {

        @MessageField(name = "stage", comments = "状态  0:准备 1:战斗 2:结束")
        public Integer stage;

        @MessageField(name = "tl", comments = "倒计时")
        public Long timeLeft;

        @MessageField(name = "wid", comments = "激战warId")
        public Long warId;

        @MessageField(name = "realm_list", comments = "参与的服务器,可能会大于2个战斗服,根据ViewUser.realmServerId判断是否是本服")
        public List<ViewSTWarSimpleInfo> realmList = Lists.newArrayList();

        @MessageField(name = "hospital")
        public ViewSuperCarnivalWarHospital hospital;

        @MessageField(name = "d")
        public String desc;

        @MessageField(name = "r", comments = "玩家活动排名,-1表示没有积分")
        public Integer rank = -1;

        @MessageField(name = "s", comments = "玩家积分, -1表示没有积分")
        public Long score = -1l;

        @MessageField(name = "target", comments = "奖励")
        public List<ActivityTask> targets;

        @MessageField(name = "r_rwd", comments = "排名奖励")
        public List<ActivityRankReward> rankRewards = Lists.newArrayList();

        @MessageField(name = "points", comments = "积分规则")
        public List<ActivityScorePoint> scorePoints = Lists.newArrayList();

        @MessageField(name = "r_alls")
    	public List<ViewSuperCarnivalRobAlliance> robAlliances = new ArrayList<>();

        @MessageField(name = "c_r")
        public Boolean canRob;

    }

}
