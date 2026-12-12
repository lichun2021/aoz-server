package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityRankRewards;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleBox;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleCarnivalWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleNormalWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCycleSpaceWar;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQuerySuperCycleInfo {

    @MessageAction(action = RPCAction.querySuperCycleInfo, comments = "查询大循环,跨服大循环数据")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.querySuperCycleInfo)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s_c", comments = "0:最强领主 1:最强时空领主 2:最强激战领主")
        public Integer superCycle;

        @MessageField(name = "t_r")
        public List<ViewActivityRankRewards> totalRewards = Lists.newArrayList();// 最强排名奖励

        @MessageField(name = "s_r")
        public List<ViewActivityRankRewards> subRewards = Lists.newArrayList();// 分阶段排名奖励

        @MessageField(name = "a_r")
        public List<ViewActivityRankRewards> alliRewards = Lists.newArrayList();// 联盟排名奖励

        @MessageField(name = "r_r")
        public List<ViewActivityRankRewards> realmRewards = Lists.newArrayList();// 王国排名奖励

        @MessageField(name = "t")
        public String title; // 标题

        @MessageField(name = "st")
        public String subTitle; // 副标题

        @MessageField(name = "d")
        public String desc; // 描述

        @MessageField(name = "stage") // 阶段奖励
        public ViewSuperCycleBox stage;

        @MessageField(name = "sctl", comments = "个人排行榜")
        public List<ViewUserSimple> superCycleTopList = Lists.newArrayList(); // 跨服大循环和本服大循环都会使用

        @MessageField(name = "tl")
        public Integer timeLeft;

        @MessageField(name = "h")
        public String header;

        @MessageField(name = "nwi", comments = "超级大循环非跨服模式数据")
        public ViewSuperCycleNormalWar normalWar;

        @MessageField(name = "swi", comments = "STWarInfo里的结构")
        public ViewSuperCycleSpaceWar spaceWar;

        @MessageField(name = "cwi", comments = "superCarnivalWarInfo里的结构")
        public ViewSuperCycleCarnivalWar carnivalWar;

        @MessageField(name = "ltu", comments = "上期最强领主")
        public ViewUserSimple lastTopUser;

        @MessageField(name = "e_v", comments = "是否是跨服大循环结束以后的展示阶段")
        public Boolean endView;

    }

}
