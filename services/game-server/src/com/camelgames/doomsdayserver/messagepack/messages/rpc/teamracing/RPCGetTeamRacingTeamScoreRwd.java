package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamScoreRwd;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetTeamRacingTeamScoreRwd {

    @MessageAction(action = RPCAction.getTeamRacingTeamScoreRwd, comments = "赛车-队伍积分领奖")
    public static class Request extends RequestMessage {

        @MessageField(name = "s", comments = "领取的分值奖励档次")
        public Integer score;

    }

    @MessageAction(action = RPCAction.getTeamRacingTeamScoreRwd)
    public static class Response extends ResponseMessage {

        @MessageField(name = "t_s_r", comments = "所有奖励状态数据")
        public List<ViewTeamScoreRwd> teamScoreRwds = Lists.newArrayList();

        @MessageField(name = "csr", comments = "客户端弹板奖励")
        public List<Reward> clientShowRewards = Lists.newArrayList();

    }

}
