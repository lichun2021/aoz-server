package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossWarReportSimple;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCCrossWarReportList {

    @MessageAction(action = RPCAction.crossWarReportList)
    public static class Request extends AlliBattleRequestMessage {

    }

    @MessageAction(action = RPCAction.crossWarReportList)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "reports")
        public List<ViewCrossWarReportSimple> reports = Lists.newArrayList();
    }

}
