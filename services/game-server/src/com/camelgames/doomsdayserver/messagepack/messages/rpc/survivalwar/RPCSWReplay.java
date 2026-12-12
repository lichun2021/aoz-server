package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarReplayNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarReplayScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarReplayTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSWReplay {
    @MessageAction(action = RPCAction.swReplay, comments = "录像")
    public static class Request extends RequestMessage {

        @MessageField(name = "war_id")
        public Long warId;

    }

    @MessageAction(action = RPCAction.swReplay)
    public static class Response extends ResponseMessage {

        @MessageField(name = "u")
        public List<ViewUserSimple> user = Lists.newArrayList();

        @MessageField(name = "a")
        public List<ViewAlliance> alli = Lists.newArrayList();

        @MessageField(name = "n")
        public List<ViewSurvivalWarReplayNode> nodes = Lists.newArrayList();

        @MessageField(name = "t")
        public List<ViewSurvivalWarReplayTroop> troops = Lists.newArrayList();

        public List<ViewSurvivalWarReplayScore> scores = Lists.newArrayList();

        @MessageField(name = "ft")
        public Integer fightTime;


    }
}
