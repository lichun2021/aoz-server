package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKInspireEffect;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKBreak {
    
    @MessageAction(action = RPCAction.tkBreak)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "t_aid")
        public long targetAllianceId;
        
        @MessageField(name = "aid", client = false)
        public Long allianceId;
        
        @MessageField(name = "act_id", client = false)
        public Long actId;
        
        @MessageField(name = "war_id", client = false)
        public Long warId;
        
        @MessageField(name = "va", client = false)
        public ViewLegendAlliInfo viewAlli;

        @MessageField(name = "vu", client = false)
        public ViewLegendUserInfo viewUser;
    }
    
    @MessageAction(action = RPCAction.tkBreak)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCTKBreak.Request innerReq;
        
        @MessageField(name = "e")
        public ViewTKInspireEffect effect;
        
        @MessageField(name = "d_c")
        public Integer destroyCount; 
    }
    
}
