package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingMotor;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCActiveTeamRacingMotor {

    @MessageAction(action = RPCAction.activeTeamRacingMotor, comments = "赛车-切换赛车")
    public static class Request extends RequestMessage {

        @MessageField(name = "id", comments = "车辆列表中车辆信息的Id")
        public Long id;

    }

    @MessageAction(action = RPCAction.activeTeamRacingMotor)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l", comments = "更换后的车辆信息,旧车+新车")
        public List<ViewTeamRacingMotor> list = Lists.newArrayList();

    }

}
