package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCWatchAlliBattle {
    @MessageAction(action = RPCAction.watchAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "nid", required = true)
        public int confNodeIndex;

        @MessageField(name = "empire_war_id", client = false)
        public Long empireWarId;
    }

    @MessageAction(action = RPCAction.watchAlliBattle)
    public static class Response extends AlliBattleResponseMessage {

        @MessageField(name = "battleData")
        public BattleData battleData;

        @MessageField(name = "inner_req", client = false)
        public RPCWatchAlliBattle.Request innerReq;

        @MessageField(name = "cache_byte")
        public byte[] cacheBytes;

        public int createTime;

        public byte[] getCacheBytes() {
            return cacheBytes;
        }

        public void setCacheBytes(byte[] cacheBytes) {
            this.cacheBytes = cacheBytes;
        }

        @MessageField(name = "empire_war_id", client = false)
        public Long empireWarId;

    }
}
