package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeam;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryTeamRacingTeamRank {

    @MessageAction(action = RPCAction.queryTeamRacingTeamRank, comments = "赛车-查询排行榜")
    public static class Request extends RequestMessage {

        /*@MessageField(name = "rt", comments = "0:个人 1:队伍")
        public Integer rankType;*/

    }

    @MessageAction(action = RPCAction.queryTeamRacingTeamRank)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t_r", comments = "当前小队的排名数据")
        public List<ViewTeamRacingTeam> teamRanks = Lists.newArrayList();

        @MessageField(name = "t_r_s", comments = "当前小队的排名")
        public Integer teamSelfRank;

    }

}
