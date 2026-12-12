package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingMotor;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryTeamRacingMotor {

    @MessageAction(action = RPCAction.queryTeamRacingMotor, comments = "赛车-查询")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryTeamRacingMotor)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l")
        public List<ViewTeamRacingMotor> list = Lists.newArrayList();

        @MessageField(name = "huc", comments = "当前挂机收益")
        public int hangUpCur;

        @MessageField(name = "tl", comments = "下次挂机倒计时, -1不展示,>=0表示剩余时间")
        public int hangUpTimeLeft;

    }

}
