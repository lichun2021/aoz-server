package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCEWUnSyncMapData {

    @MessageAction(action = RPCAction.ewUnSyncMapData, internal = true, comments = "新远征-客户端视角切离大地图")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "ewid", client = false, comments = "新远征warId")
        public Long expeditionWarId;

        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.ewUnSyncMapData, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCEWUnSyncMapData.Request innerReq;
    }

}
