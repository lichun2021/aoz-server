package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCSWSyncTroop {

    @MessageAction(action = RPCAction.swSyncTroop, internal = true, comments = "地格-同步部队数据")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "tids", comments = "客户端保存的部队id数据")
        public List<Long> troopIds;

        @MessageField(name = "lwid", client = false, comments = "地格warId")
        public Long survivalWarId;

        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.swSyncTroop, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCSWSyncTroop.Request innerReq;
    }

}
