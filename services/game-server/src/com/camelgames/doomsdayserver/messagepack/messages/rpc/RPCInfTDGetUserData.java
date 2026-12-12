package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCInfTDGetUserData {

    @MessageAction(action = RPCAction.infTDGetUserData)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.infTDGetUserData)
    public static class Response extends ResponseMessage {
        @MessageField(name = "r")
        public int record;

        @MessageField(name = "p_c")
        public int playCount;

        @MessageField(name = "w")
        public int lastWave; //玩家最近一场战斗正在进行的关卡，如果lastWave=0，表示玩家上一场战斗已经完成

        @MessageField(name = "w_s") //本周最高积分,如果是0表示没有本周积分
        public int weekMaxScore;

        @MessageField(name = "w_r") //本周的排名，注意当weekMaxScore=0的时候这个字段为空
        public Integer weekRank;

        @MessageField(name = "l_w_r") //上周的排名，只有在玩家有上周奖励的时候才会设置
        public Integer lastWeekRank;

        @MessageField(name = "l_w_s") //上周的积分，只有在玩家有上周奖励的时候才会设置
        public Integer lastWeekScore;

        @MessageField(name = "q_f_s") //直接跳过能够获得的积分
        public Integer skipFightScore;

        @MessageField(name = "q_f_c") //直接跳过能够获得的币
        public Integer skipFightCoin;
    }

}
