package com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing;

import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingAllianceInfo;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingPersonalInfo;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingServerInfo;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class GroupPurchasingQuery {

    @MessageAction(action = RPCAction.groupPurchasingQuery)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.groupPurchasingQuery)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "p")
        public ViewGroupPurchasingPersonalInfo personal;
        
        @MessageField(name = "a")
        public ViewGroupPurchasingAllianceInfo allance;
        
        @MessageField(name = "s")
        public ViewGroupPurchasingServerInfo server;
        
        @MessageField(name = "s_t")
        public Integer settleTime;
        
        @MessageField(name = "e_r")
        public Integer exchangeRate;
        
        @MessageField(name = "g")
        public Boolean guide;
        
        @MessageField(name = "all_n")
        public Boolean alliNoti;

        @MessageField(name = "n_b_p")
        public java.util.List<Integer> decoGidList = new java.util.ArrayList<Integer>();

        @MessageField(name = "i_p")
        public Boolean isPersonShowed;
    }
}
