package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingMotor;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSeeNewTeamRacingMotor {

    @MessageAction(action = RPCAction.seeNewTeamRacingMotor, comments = "赛车-查看新车-暂未实现")
    public static class Request extends RequestMessage {

        @MessageField(name = "ids")
        public List<Long> ids = Lists.newArrayList();

    }

    @MessageAction(action = RPCAction.seeNewTeamRacingMotor)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l")
        public List<ViewTeamRacingMotor> list = Lists.newArrayList();

    }

}
