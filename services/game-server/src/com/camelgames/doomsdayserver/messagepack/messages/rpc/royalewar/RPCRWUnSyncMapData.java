package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCRWUnSyncMapData {

    @MessageAction(action = RPCAction.rwUnSyncMapData, internal = true, comments = "蛮荒-客户端视角切离大地图")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "warId", client = false, comments = "吃鸡warId")
        public Long royalWarId;

        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.rwUnSyncMapData, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCRWUnSyncMapData.Request innerReq;
    }

}
