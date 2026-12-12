package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamUserSimple;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSeeTeamInfoSimple {

    @MessageAction(action = RPCAction.SeeTeamInfoSimple, comments = "查看队伍简单信息展示")
    public static class Request extends RequestMessage {

        @MessageField(name = "id", comments = "队伍Id")
        public long id;

    }

    @MessageAction(action = RPCAction.SeeTeamInfoSimple)
    public static class Response extends ResponseMessage {

        @MessageField(name = "u_l")
        public List<ViewTeamUserSimple> list = Lists.newArrayList();

    }

}
