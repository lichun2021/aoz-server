package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTeamSimple;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTeamRacingGetOneTeamInfo {

    @MessageAction(action = RPCAction.teamRacingGetOneTeamInfo, comments = "查看其他单个队伍")
    public static class Request extends RequestMessage {

        @MessageField(name = "id", required = true, comments = "客户端查询的队伍Id")
        public Long teamId;

    }

    @MessageAction(action = RPCAction.teamRacingGetOneTeamInfo, comments = "查看其他队伍")
    public static class Response extends ResponseMessage {

        @MessageField(name = "v", comments = "队伍的简单信息")
        public ViewTeamRacingTeamSimple view;


    }

}
