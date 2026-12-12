package com.camelgames.doomsdayserver.messagepack.messages.rpc.race;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliVsHistoryInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCAlliVsHistoryInfo {

    @MessageAction(action = RPCAction.alliVsHistoryInfo)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "aid", client = false)
        public Long allianceId;
    }

    @MessageAction(action = RPCAction.alliVsHistoryInfo)
    public static class Response extends AlliBattleResponseMessage {

        @MessageField(name = "l")
        public List<ViewAlliVsHistoryInfo> list = Lists.newArrayList();

    }

}
