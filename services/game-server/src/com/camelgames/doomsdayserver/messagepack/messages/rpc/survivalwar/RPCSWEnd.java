package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWEnd {

    @MessageAction(action = RPCAction.swEnd)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.swEnd)
    public static class Response extends ResponseMessage {
        @MessageField(name = "a_r")
        public Integer alliRank;
        @MessageField(name = "a_s", comments = "联盟段位分")
        public Long alliScore;
        @MessageField(name = "a_b_s", comments = "联盟之前的段位分")
        public Long alliBeforeScore;
        @MessageField(name = "u_r")
        public Integer userRank;
        @MessageField(name = "u_s", comments = "个人段位分")
        public Long userScore;
        @MessageField(name = "u_b_s", comments = "个人之前段位分")
        public Long userBeforeScore;
        @MessageField(name = "i_l_p",comments = "联盟是否段位保护")
        public Boolean isLadderProtected;
    }

}
