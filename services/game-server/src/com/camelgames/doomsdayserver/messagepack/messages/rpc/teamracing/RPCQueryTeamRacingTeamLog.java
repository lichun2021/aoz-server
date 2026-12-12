package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeamLog;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryTeamRacingTeamLog {

    @MessageAction(action = RPCAction.queryTeamRacingTeamLog, comments = "赛车-查询日志-暂未实现")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryTeamRacingTeamLog)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l")
        public List<ViewTeamRacingTeamLog> list = Lists.newArrayList();

    }

}
