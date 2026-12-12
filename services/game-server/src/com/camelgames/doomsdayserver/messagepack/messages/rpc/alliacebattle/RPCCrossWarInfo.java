package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossWarInfo {

    @MessageAction(action = RPCAction.crossWarInfo)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "aid", client = false)
        public Long allianceId; // 联盟id
    }

    @MessageAction(action = RPCAction.crossWarInfo)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "gr")
        public Integer globalRank; // <0 没有排名, 全服总排名
        @MessageField(name = "sr")
        public Integer serverRank;// <0 没有排名, 单服总排名
        @MessageField(name = "bs")
        public Integer battleScore;
        @MessageField(name = "wc")
        public Integer winCount;
        @MessageField(name = "lc")
        public Integer loseCount;
        @MessageField(name = "wr")
        public Float winRate;

        @MessageField(name = "s_truce")
        public Integer startTruce;
        @MessageField(name = "e_truce")
        public Integer endTruce;

        @MessageField(name = "power")
        public Long alliancePower;

        // 2016-06-10 12:00:00
        @MessageField(name = "ts")
        public String timeStr;

        @MessageField(name = "tutc")
        public int timeUTC;

        @MessageField(name = "gcr")
        public Integer globalChallengerRank; // 全球段位划分

        @MessageField(name = "str")
        public Integer starRank; // 星球排名

        @MessageField(name = "inr", client = false)
        public RPCCrossWarInfo.Request innerReq;

    }

}
