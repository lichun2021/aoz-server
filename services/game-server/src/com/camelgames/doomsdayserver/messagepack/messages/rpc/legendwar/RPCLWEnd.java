package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;

public class RPCLWEnd {

    @MessageAction(action = RPCAction.lwEnd)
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

        @MessageField(name = "w_t")
        public Integer warType; // 1036.蛮荒 1048.新远征 1071.跑马圈地

        @MessageField(name = "a_r")
        public Integer alliRank;

    }

}
