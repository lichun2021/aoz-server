package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingBroadcast;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingTrapResp;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCTrapTeamRacingMotor {

    @MessageAction(action = RPCAction.trapTeamRacingMotor, comments = "赛车-抽")
    public static class Request extends RequestMessage {

        @MessageField(name = "tt", comments = "抽取类型:0:免费送  1:低级用道具  2:使用黄金 3:高级使用道具")
        public Integer trapType;

        @MessageField(name = "c")
        public Integer count;

    }

    @MessageAction(action = RPCAction.trapTeamRacingMotor)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t_r_s", comments = "抽奖结果列表")
        public List<ViewTeamRacingTrapResp> trapResps = Lists.newArrayList();

        @MessageField(name = "trtt", comments = "用户当前黄金次数")
        public Integer teamRacingTrapTimes;

        @MessageField(name = "br", comments = "跨服广播列表")
        public List<ViewTeamRacingBroadcast> brs;

    }

}
