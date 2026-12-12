package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewViceCityWarWinner;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryViceCityWinners {

    @MessageAction(action = RPCAction.queryViceCityWinners)
    public static class Request extends RequestMessage {
        @MessageField(name = "node_id", order = 0)
        public Long nodeId;
    }

    @MessageAction(action = RPCAction.queryViceCityWinners)
    public static class Response extends ResponseMessage {
        @MessageField(name = "winners")
        public List<ViewViceCityWarWinner> winners = Lists.newArrayList();
    }

}
