package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewViceCityWarRankItem;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetViceCityWarRank {

    @MessageAction(action = RPCAction.getViceCityWarRank)
    public static class Request extends RequestMessage {
        @MessageField(name = "city_n")
        public Long cityNodeId; 
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getViceCityWarRank)
    public static class Response extends ResponseMessage {
        @MessageField(name = "ranks")
        public List<ViewViceCityWarRankItem> ranks;
    }
}
