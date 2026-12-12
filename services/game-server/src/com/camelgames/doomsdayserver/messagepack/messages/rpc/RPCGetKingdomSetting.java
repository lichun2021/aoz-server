package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetKingdomSetting {

    @MessageAction(action = RPCAction.getKingdomSetting)
    public static class Request extends ForwardableRequestMessage {
        @Override
        public boolean isLog() {
            return true;
        }
    }

    @MessageAction(action = RPCAction.getKingdomSetting)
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
