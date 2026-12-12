package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCGetKingdomWarDefendTroops {

    @MessageAction(action = RPCAction.getKingdomWarDefendTroops)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "id", required = true)
        public long nodeId;
        
        @MessageField(name = "lwid", client = false, comments = "蛮荒warId")
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
        
        @MessageField(name = "rwid", client = false, comments = "吃鸡warId")
        public Long royalWarId;


        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getKingdomWarDefendTroops)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "alli")
        public ViewAlliance alliance;
        @MessageField(name = "trp")
        public List<ViewTroop> troops;
        @MessageField(name = "usr")
        public ViewUserSimple user;
        @MessageField(name = "mrn")
        public Integer maxReinforceNum;
        
        @MessageField(name = "inner_req", client = false)
        public RPCGetKingdomWarDefendTroops.Request innerReq;
    }

}
