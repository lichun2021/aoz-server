package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCCrossWarSearchAlliance {

    @MessageAction(action = RPCAction.crossWarSearchAlliance)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "keyword")
        public String keyword;
    }

    @MessageAction(action = RPCAction.crossWarSearchAlliance)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "alliances")
        public List<ViewAlliance> allianceList = Lists.newArrayList();
    }

}
