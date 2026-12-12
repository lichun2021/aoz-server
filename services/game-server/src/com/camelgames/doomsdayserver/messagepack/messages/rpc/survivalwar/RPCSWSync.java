package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSWSync {

    @MessageAction(action = RPCAction.swSync, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "v1")
        public Long warId;
        @MessageField(name = "v2")
        public long startTime;
        @MessageField(name = "v3")
        public long endTime;
        @MessageField(name = "v4")
        public int warStatus;
        @MessageField(name = "v5")
        public long winAllianceId;
        @MessageField(name = "v6")
        public int battleServerId;
        @MessageField(name = "v7")
        public long activityId;
        @MessageField(name = "v10")
        public int warType;
        @MessageField(name = "v11")
        public long warTime;
        @MessageField(name = "v12")
        public int warIndex;
        @MessageField(name = "v13")
        public List<Long> warAlliIds;
        @MessageField(name = "v20")
        public List<Long> allWarTroops;
        @MessageField(name = "v21")
        public List<Long> alliScores = Lists.newArrayList();
        @MessageField(name = "v22")
        public List<Long> userScores = Lists.newArrayList();
        @MessageField(name = "v23")
        public long weekStart;
        @MessageField(name = "v24")
        public List<Long> alliOrders = Lists.newArrayList();
        @MessageField(name = "v25")
        public List<Long> userOrders = Lists.newArrayList();
        @MessageField(name = "v26")
        public int mapIdx;
        @MessageField(name = "v27")
        public List<Long> alliBeforeScores = Lists.newArrayList();
        @MessageField(name = "l_p_allis",comments = "段位保护的联盟")
        public List<Long> ladderProAlliances = Lists.newArrayList();
    }

}
