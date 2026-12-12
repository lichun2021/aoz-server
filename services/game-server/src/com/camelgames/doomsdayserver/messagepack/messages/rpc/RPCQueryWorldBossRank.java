package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWorldBossRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryWorldBossRank {

    @MessageAction(action = RPCAction.queryWorldBossRank)
    public static class Request extends RequestMessage {
        @MessageField(name = "t")
        public Integer activityType; // 活动类型                
    }

    @MessageAction(action = RPCAction.queryWorldBossRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "h_c")
        public boolean hasCurrentRank;

        @MessageField(name = "h_r")
        public List<ViewWorldBossRank> historyRanks = Lists.newArrayList();
    }

}
