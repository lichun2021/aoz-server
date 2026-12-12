package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCLWUnSyncMapData {

    @MessageAction(action = RPCAction.lwUnSyncMapData, internal = true, comments = "蛮荒-客户端视角切离大地图")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "warId", client = false, comments = "蛮荒warId")
        public Long legendWarId;

        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.lwUnSyncMapData, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCLWUnSyncMapData.Request innerReq;
    }

}
