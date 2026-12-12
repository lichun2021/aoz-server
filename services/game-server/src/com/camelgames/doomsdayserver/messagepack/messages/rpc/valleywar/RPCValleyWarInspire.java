package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCValleyWarInspire {
    @MessageAction(action = RPCAction.valleyWarInspire)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "aid", client = false)
        public Long allianceId;
        
        @MessageField(name = "act_id", client = false)
        public Long actId;
        
        @MessageField(name = "coin", client = false)
        public Integer coin;
        
        
        @MessageField(name = "va", client = false)
        public ViewLegendAlliInfo viewAlli;

        @MessageField(name = "vu", client = false)
        public ViewLegendUserInfo viewUser;
    }

    @MessageAction(action = RPCAction.valleyWarInspire)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "inr", client = false)
        public RPCValleyWarInspire.Request innerReq;
        
        @MessageField(name = "pay", client = false)
        public Integer pay;
        
        @MessageField(name = "honor", client = false)
        public Integer honor;
        
        @MessageField(name = "p")
        public List<Integer> progress;
        
        @MessageField(name = "c")
        public Integer count;
    }
}
