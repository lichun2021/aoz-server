package com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarSimpleInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSTWarInfo {

    @MessageAction(action = RPCAction.STWarInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.STWarInfo)
    public static class Response extends ResponseMessage {

        @MessageField(name = "stage")
        public Integer stage; // 1.等待期 2.准备期 3.战斗中

        @MessageField(name = "tl")
        public Integer timeLeft;

        @MessageField(name = "wid")
        public Long warId;

        @MessageField(name = "att")
        public Boolean attack;

        @MessageField(name = "atk")
        public ViewSTWarSimpleInfo attacker;

        @MessageField(name = "def")
        public ViewSTWarSimpleInfo defender;

        @MessageField(name = "a_s")
        public Long alliScore;

        @MessageField(name = "a_r")
        public Integer alliRank;

        @MessageField(name = "u_s")
        public Long userScore;

        @MessageField(name = "u_r")
        public Integer userRank;

        @MessageField(name = "l_k")
        public Boolean lastKing;

        @MessageField(name = "k_c")
        public Long killCount;

        @MessageField(name = "d_c")
        public Long deadCount;

        @MessageField(name = "a_w")
        public Long atkWin;

        @MessageField(name = "d_w")
        public Long defWin;

    }
}
