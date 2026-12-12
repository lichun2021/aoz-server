package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeam;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTeamRacingTeamsForShow {

    @MessageAction(action = RPCAction.TeamRacingTeamsForShow, comments = "查看其他队伍")
    public static class Request extends RequestMessage {

        @MessageField(name = "ids", comments = "客户端查询内存已经检索的队伍Id,key:sid-tid,sid-tid... 数组")
        public List<String> teamIds = Lists.newArrayList();

        @MessageField(name = "k", comments = "关键字")
        public String keyword = "";
    }

    @MessageAction(action = RPCAction.TeamRacingTeamsForShow, comments = "查看其他队伍")
    public static class Response extends ResponseMessage {

        @MessageField(name = "l", comments = "十个规则查询出来的组")
        public List<ViewTeamRacingTeam> list = Lists.newArrayList();


    }

}
