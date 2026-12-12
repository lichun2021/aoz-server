package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingLvlRwd;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingMotor;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTransferFormMotor {

    @MessageAction(action = RPCAction.transferFromMotor, comments = "赛车-改造加强")
    public static class Request extends RequestMessage {

        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "l")
        public Integer lvl;

        @MessageField(name = "c")
        public Integer cnt;

    }

    @MessageAction(action = RPCAction.transferFromMotor)
    public static class Response extends ResponseMessage {

        @MessageField(name = "p")
        public ViewTeamRacingMotor motor;

        @MessageField(name = "fc", comments = "当前升级道具数量")
        public Integer upgradeItemNum;

        @MessageField(name = "c", comments = "暴击")
        public int crit = 1;

        @MessageField(name = "l", comments = "lvl_r")
        public List<ViewTeamRacingLvlRwd> lvlRwds = Lists.newArrayList();

    }

}
