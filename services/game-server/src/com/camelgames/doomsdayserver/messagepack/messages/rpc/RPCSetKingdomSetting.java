package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSetKingdomSetting {

    @MessageAction(action = RPCAction.setKingdomSetting)
    public static class Request extends RequestMessage {
        @MessageField(name = "k_f")
        public Integer kingdomFlag;
        @MessageField(name = "k_m")
        public String kingdomName;
        @MessageField(name = "k_r")
        public Integer kingdomResource;
        @MessageField(name = "queen")
        public Boolean kingdomQueen;
    }

    @MessageAction(action = RPCAction.setKingdomSetting)
    public static class Response extends ResponseMessage {

        @MessageField(name = "k_n")
        public String kingdomName;

        @MessageField(name = "k_n_t")
        public Integer setKingdomNameTime;

        @MessageField(name = "k_f")
        public Integer kingdomFlag;

        @MessageField(name = "k_r")
        public Integer kingdomResource;

        @MessageField(name = "k_r_t")
        public Integer kingdomResourceTime;

        @MessageField(name = "queen")
        public Boolean kingdomQueen;
    }

}
