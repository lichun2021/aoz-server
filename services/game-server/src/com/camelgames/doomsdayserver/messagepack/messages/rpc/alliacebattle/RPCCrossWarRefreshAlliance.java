package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCCrossWarRefreshAlliance {

    @MessageAction(action = RPCAction.crossWarRefreshAlliance)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "start_t")
        public Integer startTime;
        @MessageField(name = "end_t")
        public Integer endTime;
        @MessageField(name = "page")
        public Integer page;
    }

    @MessageAction(action = RPCAction.crossWarRefreshAlliance)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "alliances")
        public List<ViewAlliance> allianceList = Lists.newArrayList();
        @MessageField(name = "page")
        public Integer page;
    }

}
