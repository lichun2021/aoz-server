package com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity;

import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityFloor;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityStage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCBuildActivityBuild {

    @MessageAction(action = RPCAction.buildActivityBuild)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "c", comments = "盖楼次数")
        public int count;
        @MessageField(name = "act_id", client = false)
        public long actId;
        @MessageField(name = "bl_t", client = false)
        public String logToken;
    }

    @MessageAction(action = RPCAction.buildActivityBuild)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "f", comments = "当前层数")
        public int floor;

        @MessageField(name = "s")
        public int score;
        @MessageField(name = "ub")
        public int userBuild;

        @MessageField(name = "fs", comments = "最近10层的信息")
        public List<ViewBuildActivityFloor> floors;

        @MessageField(name = "inr", client = false)
        public RPCBuildActivityBuild.Request innerReq;

        @MessageField(name = "gid", client = false)
        public int groupId;

        @MessageField(name = "f_s")
        public int floorScore;

        @MessageField(name = "stgs")
        public List<ViewBuildActivityStage> stages;

    }
}
