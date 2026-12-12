package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingScoreHistory;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

/**
 * @Title: RPCGetTeamRacingScoreHistory
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing.RPCGetTeamRacingScoreHistory.java
 * @Description: 玩家积分获得历史
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-07-06
 */
public class RPCQueryUserTeamRacingScoreHistory {

    @MessageAction(action = RPCAction.queryUserTeamRacingScoreHistory)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryUserTeamRacingScoreHistory)
    public static class Response extends ResponseMessage {

        @MessageField(name = "h", comments = "客户端弹板奖励")
        public List<ViewTeamRacingScoreHistory> scoreHistories = Lists.newArrayList();


    }

}
