package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarSimpleInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCCrossKingdomWarInfo {

    @MessageAction(action = RPCAction.crossKingdomWarInfo)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.crossKingdomWarInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s")
        public Integer stage; // 1.调整期 2.宣战器 3.战斗前准备 4.战斗中
        @MessageField(name = "s_tl")
        public Integer stageTimeLeft;// 各阶段剩余时间

        @MessageField(name = "xp_r")
        public Integer xpRank; // 全球排名
        @MessageField(name = "xp")
        public Integer xp; // 远征势力值
        @MessageField(name = "l_tl")
        public Integer kingdomNum; // 参战国王数量

        @MessageField(name = "w_c")
        public Integer winCount;
        @MessageField(name = "l_c")
        public Integer loseCount;

        @MessageField(name = "sl")
        public List<ViewCrossKingdomWarSimpleInfo> warList = Lists.newArrayList();
    }

}
