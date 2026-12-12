package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleReplayLevelInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCWatcherSyncAlliBattle {
    @MessageAction(action = RPCAction.watcherSyncAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "wid")
        public Long warId;
    }

    @MessageAction(action = RPCAction.watcherSyncAlliBattle)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "levels")
        public List<ViewAlliBattleReplayLevelInfo> levels;

        @MessageField(name = "frameTime")
        public Float frameTime;

        @MessageField(name = "blt")
        public Integer battleLeftTime; // 距离战斗开始时间 ,负数代表还有多少时间开始,正数代表还有多少时间结束

        @MessageField(name = "wt")
        public Integer warType; // 0跨服战,1联盟副本

        @MessageField(name = "inner_req", client = false)
        public RPCWatcherSyncAlliBattle.Request innerReq;

    }
}
