package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCEWSyncTroop {

    @MessageAction(action = RPCAction.ewSyncTroop, internal = true, comments = "新远征-同步部队数据")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "tids", comments = "客户端保存的部队id数据")
        public List<Long> troopIds;

        @MessageField(name = "ewid", client = false, comments = "新远征warId")
        public Long expeditionWarId;

        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.ewSyncTroop, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inner_req", client = false)
        public RPCEWSyncTroop.Request innerReq;
    }

}
