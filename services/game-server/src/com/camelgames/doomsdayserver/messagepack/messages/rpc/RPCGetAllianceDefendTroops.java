package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetAllianceDefendTroops {

    @MessageAction(action = RPCAction.getAllianceDefendTroops)
    public static class Request extends RequestMessage {
        @MessageField(name = "bid")
        public Long buildingId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceDefendTroops)
    public static class Response extends ResponseMessage {
        @MessageField(name = "t")
        public List<ViewTroop> troops = Lists.newArrayList();
        @MessageField(name = "mrn")
        public Integer maxReinforceNum;
    }

}
