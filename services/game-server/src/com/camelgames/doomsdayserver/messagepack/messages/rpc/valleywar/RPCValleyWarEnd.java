package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCValleyWarEnd {

    @MessageAction(action = RPCAction.valleyWarEnd)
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
