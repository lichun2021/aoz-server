package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewTeamRacingMotor;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDecomposeTeamRacingMotor {

    @MessageAction(action = RPCAction.decomposeTeamRacingMotor, comments = "赛车-分解赛车")
    public static class Request extends RequestMessage {

        @MessageField(name = "ids", comments = "分解的赛车Id")
        public List<Long> ids = Lists.newArrayList();

    }

    @MessageAction(action = RPCAction.decomposeTeamRacingMotor)
    public static class Response extends ResponseMessage {

        @MessageField(name = "rwds", comments = "获得的物品列表")
        public List<Reward> rwds = Lists.newArrayList();

        @MessageField(name = "fc", comments = "当前用来加成道具数量,此数值和前端确认使用位置")
        public Integer itemNum;

        @MessageField(name = "l", comments = "分解后的车辆信息列表")
        public List<ViewTeamRacingMotor> list = Lists.newArrayList();

    }

}
