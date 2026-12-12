package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.google.common.collect.Lists;

public class RPCLWSyncWar {

    @MessageAction(action = RPCAction.lwSyncWar, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "v1")
        public Long warId;
        @MessageField(name = "v2")
        public int startTime;
        @MessageField(name = "v3")
        public int endTime;
        @MessageField(name = "v4")
        public int status;
        @MessageField(name = "v5")
        public int fight1;
        @MessageField(name = "v6")
        public int fight1End;
        @MessageField(name = "v7")
        public int fight2;
        @MessageField(name = "v8")
        public int fight2End;
        @MessageField(name = "v9")
        public int fight3;
        @MessageField(name = "v10")
        public int fight3End;
        @MessageField(name = "v11")
        public int fight4;
        @MessageField(name = "v12")
        public int fight4End;
        @MessageField(name = "v13")
        public List<Integer> servers = Lists.newArrayList();
        @MessageField(name = "v14")
        public int battleServerId;
        @MessageField(name = "v15")
        public long activityId;

        @MessageField(name = "v16")
        public Long relamScore;
        @MessageField(name = "v17")
        public List<Long> alliScore;
        @MessageField(name = "v18")
        public List<Long> userScore;
        @MessageField(name = "v19")
        public Integer stage;
        @MessageField(name = "v20")
        public List<Long> allWarTroops;
    }

}
