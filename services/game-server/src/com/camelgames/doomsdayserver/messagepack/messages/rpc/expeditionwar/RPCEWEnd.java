package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;

public class RPCEWEnd {

    @MessageAction(action = RPCAction.ewEnd)
    public static class Response extends ResponseMessage {

        @MessageField(name = "s")
        public Integer stage;

        @MessageField(name = "r_s")
        public Long relamScore;

        @MessageField(name = "a_s")
        public Long alliScore;

        @MessageField(name = "u_s")
        public Long userScore;
        
        @MessageField(name = "n_r")
        public Boolean needRelogin;
        
    }

}
