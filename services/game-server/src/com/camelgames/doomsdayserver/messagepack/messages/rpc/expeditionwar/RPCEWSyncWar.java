package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCEWSyncWar {

    @MessageAction(action = RPCAction.ewSyncWar, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "v1")
        public long warId;
        @MessageField(name = "v2")
        public long startTime;
        @MessageField(name = "v3")
        public long endTime;
        @MessageField(name = "v4")
        public int warType;
        @MessageField(name = "v5")
        public int warStatus;
        @MessageField(name = "v6")
        public long fight1;
        @MessageField(name = "v7")
        public long fight1End;
        @MessageField(name = "v8")
        public long fight2;
        @MessageField(name = "v9")
        public long fight2End;
        @MessageField(name = "v10")
        public long fight3;
        @MessageField(name = "v11")
        public long fight3End;
        @MessageField(name = "v12")
        public int battleServerId;
        @MessageField(name = "v13")
        public long activityId;
        @MessageField(name = "v14")
        public long seasonIdx;
        @MessageField(name = "v15")
        public long loopIdx;
        @MessageField(name = "v16")
        public int winServerId;
        @MessageField(name = "v17")
        public long createTime;

        @MessageField(name = "v18")
        public Long relamScore;
        @MessageField(name = "v19")
        public List<Long> alliScore;
        @MessageField(name = "v20")
        public List<Long> userScore;
        @MessageField(name = "v21")
        public Integer stage;
        @MessageField(name = "v22")
        public List<Long> allWarTroops;
    }

}
