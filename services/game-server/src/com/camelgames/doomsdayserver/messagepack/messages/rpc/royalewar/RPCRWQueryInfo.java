package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWStatus;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRWQueryInfo {
    @MessageAction(action = RPCAction.rwQueryInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.rwQueryInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rws")
        public ViewRWStatus royalWarStatus;

        @MessageField(name = "isout", comments = "当前阶段玩家晋级情况 -1未参加 0淘汰 1晋级")
        public Integer curStatusPass;

        @MessageField(name = "iswatch", comments = "true:可以观战 false:不可观战")
        public Boolean isWatch;

        @MessageField(name = "rank", comments = "排行榜前3名信息")
        public List<ViewUserSimple> ranks = Lists.newArrayList();

        @MessageField(name = "ft")
        public List<Integer> fightTime = Lists.newArrayList();

        @MessageField(name = "ss", comments = "参加场次的阶段晋级情况 1:晋级第一阶段 2:晋级第二阶段 3:晋级第三阶段")
        public Integer stageStates;

        @MessageField(name = "s_sta")
        public List<Integer> stageStatus;

        @MessageField(name = "cl", comments = "可以参加的城市等级")
        public Integer cityLevel;

        @MessageField(name = "p_c")
        public Integer payRewardCount;

        @MessageField(name = "fet")
        public Integer fightEndTime;
    }
}
