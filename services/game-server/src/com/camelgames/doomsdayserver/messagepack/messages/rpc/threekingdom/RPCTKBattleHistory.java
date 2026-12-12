package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKBattleHistory;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
public class RPCTKBattleHistory {

    @MessageAction(action = RPCAction.tkBattleHistory, comments = "战绩")
    public static class Request extends RequestMessage {
        @MessageField(name = "war_id")
        public long warId;
    }

    @MessageAction(action = RPCAction.tkBattleHistory)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public List<ViewTKBattleHistory> list = Lists.newArrayList();
    }

}
