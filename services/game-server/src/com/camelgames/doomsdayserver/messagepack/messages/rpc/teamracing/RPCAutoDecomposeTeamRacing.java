package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;

public class RPCAutoDecomposeTeamRacing {

    @MessageAction(action = RPCAction.autoDecomposeTeamRacingMotor, comments = "赛车-设置自动放生等级")
    public static class Request extends RequestMessage {

        @MessageField(name = "a_d", comments = "-1表示不设置, 设置1表示小于等于1的自动放生")
        public List<Integer> autoDecompose;

    }

    @MessageAction(action = RPCAction.autoDecomposeTeamRacingMotor, comments = "赛车-设置自动放生等级")
    public static class Response extends ResponseMessage {

        @MessageField(name = "a_d", comments = "-1表示不设置, 设置1表示小于等于1的自动放生")
        public List<Integer> autoDecompose;

    }

}
