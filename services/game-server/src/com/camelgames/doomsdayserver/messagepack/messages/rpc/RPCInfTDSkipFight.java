package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCInfTDSkipFight {

    @MessageAction(action = RPCAction.infTDSkipFight)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.infTDSkipFight)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s_s") //跳过战斗是否成功        
        public Boolean skipSucess;

        @MessageField(name = "q_f_s") //直接跳过获得的积分
        public Integer skipFightScore;

        @MessageField(name = "q_f_c") //直接跳过获得的币
        public Integer skipFightCoin;
    }

}
