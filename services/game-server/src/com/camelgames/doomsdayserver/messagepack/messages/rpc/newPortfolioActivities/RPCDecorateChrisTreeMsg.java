package com.camelgames.doomsdayserver.messagepack.messages.rpc.newPortfolioActivities;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDecorateChrisTreeMsg {
    

    @MessageAction(action = RPCAction.decorateChrisTreeMsg)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "u_n")
        public String userName;
        
        @MessageField(name = "g_g")
        public int giveGid;
        
        @MessageField(name = "g_l")
        public int giveGidLv;
        
        @MessageField(name = "u_g")
        public int useGid;
        
        @MessageField(name = "tips")
        public String tips;
    }
}
