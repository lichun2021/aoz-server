package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingLvlRwd;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetTeamRacingLvlRwd {

    @MessageAction(action = RPCAction.getTeamRacingLvlRwd, comments = "赛车-等级领奖")
    public static class Request extends RequestMessage {

        @MessageField(name = "lvl", comments = "领取的等级")
        public Integer lvl;

    }

    @MessageAction(action = RPCAction.getTeamRacingLvlRwd)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l", comments = "lvl_r")
        public List<ViewTeamRacingLvlRwd> lvlRwds = Lists.newArrayList();

        @MessageField(name = "csr", comments = "客户端弹板奖励")
        public List<Reward> clientShowRewards = Lists.newArrayList();

    }

}
