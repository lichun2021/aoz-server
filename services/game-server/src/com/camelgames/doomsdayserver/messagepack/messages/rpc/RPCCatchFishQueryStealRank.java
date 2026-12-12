package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCatchFishRank;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishQueryStealRank {

    @MessageAction(action = RPCAction.catchFishQueryStealRank)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "aid", client = false)
        public long aid;
        @MessageField(name = "g_id", client = false)
        public int groupId;
        @MessageField(name = "s_id_l", client = false, comments = "需要同步一下这些玩家被偷的次数")
        public List<Long> stealIdList;
        @MessageField(name = "r")
        public boolean refresh;
    }
    
    @MessageAction(action = RPCAction.catchFishQueryStealRank)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "s_l")
        public List<ViewCatchFishRank> stealUserIdList;
        @MessageField(name = "r_c")
        public int refreshCost;
        @MessageField(name = "m_n", comments = "偷鱼用的捞网剩余数量")
        public int stealMapNum;
        @MessageField(name = "t", comments = "自动刷新剩余时间")
        public int timeSec;
        @MessageField(name = "req", client = false)
        public RPCCatchFishQueryStealRank.Request request;
    }
}
