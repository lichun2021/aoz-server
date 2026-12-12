package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeam;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSearchTeamForJoin {

    @MessageAction(action = RPCAction.searchTeamRacingTeamForJoin, comments = "赛车-搜索队伍")
    public static class Request extends RequestMessage {

        @MessageField(name = "k", comments = "关键字")
        public String keyword = "";

        @MessageField(name = "ids", comments = "客户端查询内存已经检索的队伍Id")
        public List<Long> teamIds = Lists.newArrayList();

    }

    @MessageAction(action = RPCAction.searchTeamRacingTeamForJoin)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l", comments = "含已经申请的队伍信息+十个规则查询出来的组")
        public List<ViewTeamRacingTeam> list = Lists.newArrayList();

    }

}
