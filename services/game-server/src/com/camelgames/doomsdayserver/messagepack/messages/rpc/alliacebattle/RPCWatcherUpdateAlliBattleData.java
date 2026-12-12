package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdateDataReplayRecord;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCWatcherUpdateAlliBattleData {
    @MessageAction(action = RPCAction.watcherUpdateAlliBattleData)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "stf")
        public int startFrame;

        @MessageField(name = "etf")
        public int endFrame;

        // 最近30秒的帧数据,可能会和用户的syncAlliBattle有重复,需要客户端过滤掉无效的record
        @MessageField(name = "records")
        public List<ViewAlliBattleUpdateDataReplayRecord> updates;

        @MessageField(name = "wid")
        public long warId;

    }

}
