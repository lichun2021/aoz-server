package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import static org.junit.Assert.fail;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWInspire {
    @MessageAction(action = RPCAction.swInspire)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "aid", client = false)
        public Long allianceId;
        
        @MessageField(name = "act_id", client = false)
        public Long actId;
        
        @MessageField(name = "war_id", client = false)
        public Long warId;
        
        @MessageField(name = "coin", client = false)
        public Integer coin;
        
        @MessageField(name = "va", client = false)
        public ViewLegendAlliInfo viewAlli;

        @MessageField(name = "vu", client = false)
        public ViewLegendUserInfo viewUser;
        
    }

    @MessageAction(action = RPCAction.swInspire)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "inr", client = false)
        public RPCSWInspire.Request innerReq;
        
        @MessageField(name = "pay", client = false)
        public Integer pay;
        
        @MessageField(name = "honor", client = false)
        public Integer honor;
        
        @MessageField(name = "c")
        public Integer count;
        
        @MessageField(name = "u_i_l",client = false)
        public String userInspireLog;
        
        @MessageField(name = "add_tl",client = false)
        public Integer addTroopLimit;
    }
}
