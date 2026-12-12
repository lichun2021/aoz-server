package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWFieldScore;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRWSyncWar {
    @MessageAction(action = RPCAction.rwSyncWar, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "warId")
        public Long warId;

        @MessageField(name = "st")
        public int startTime;

        @MessageField(name = "et")
        public int endTime;

        @MessageField(name = "s")
        public int status;

        @MessageField(name = "f1s1")
        public int fight1S1;

        @MessageField(name = "f1s2")
        public int fight1S2;

        @MessageField(name = "f1s3")
        public int fight1S3;

        @MessageField(name = "f1end")
        public int fight1End;

        @MessageField(name = "f2s1")
        public int fight2S1;

        @MessageField(name = "f2s2")
        public int fight2S2;

        @MessageField(name = "f2s3")
        public int fight2S3;

        @MessageField(name = "f2end")
        public int fight2End;

        @MessageField(name = "f3s1")
        public int fight3S1;

        @MessageField(name = "f3s2")
        public int fight3S2;

        @MessageField(name = "f3s3")
        public int fight3S3;

        @MessageField(name = "f3end")
        public int fight3End;

        @MessageField(name = "servers")
        public List<List<Integer>> servers = Lists.newArrayList();

        @MessageField(name = "bservers")
        public int battleServerId;

        @MessageField(name = "activityId")
        public long activityId;

        @MessageField(name ="f_s")
        public List<ViewRWFieldScore> fieldScores = Lists.newArrayList();

        @MessageField(name = "awt")
        public List<Long> allWarTroops;

        @MessageField(name = "is_s_s")
        public Integer stageSwitch;
    }
}
