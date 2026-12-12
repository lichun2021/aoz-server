package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyBattleHistory;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
public class RPCValleyWarBattleHistory {

    @MessageAction(action = RPCAction.valleyWarBattleHistory, comments = "战绩")
    public static class Request extends RequestMessage {

        @MessageField(name = "war_id")
        public long warId;

    }

    @MessageAction(action = RPCAction.valleyWarBattleHistory)
    public static class Response extends ResponseMessage {

        @MessageField(name = "l")
        public List<ViewValleyBattleHistory> list = Lists.newArrayList();


    }

}
