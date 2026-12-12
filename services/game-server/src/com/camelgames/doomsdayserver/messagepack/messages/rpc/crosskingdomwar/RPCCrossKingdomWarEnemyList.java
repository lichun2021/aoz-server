package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarSimpleInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCCrossKingdomWarEnemyList {

    @MessageAction(action = RPCAction.crossKingdomWarEnemyList)
    public static class Request extends CrossRequestMessage {

    }

    @MessageAction(action = RPCAction.crossKingdomWarEnemyList)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "l")
        public List<ViewCrossKingdomWarSimpleInfo> list = Lists.newArrayList();
        @MessageField(name = "inr", client = false)
        public RPCCrossKingdomWarEnemyList.Request innerReq;
    }

}
