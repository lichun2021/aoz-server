package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;

public class RPCEWSyncMapData {

    @MessageAction(action = RPCAction.ewSyncMapData, internal = true, comments = "新远征-同步大地图数据")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "x", required = true, comments = "客户端视图x")
        public int x;
        @MessageField(name = "y", required = true, comments = "客户端视图y")
        public int y;
        @MessageField(name = "need_castle", comments = "客户端需要获取自己城堡的大地图数据")
        public Boolean needCastle; // 客户端需要获取自己城堡的大地图数据

        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.ewSyncMapData, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCEWSyncMapData.Request innerReq;
        @MessageField(name = "mapData")
        public ViewMapData mapData;
    }

}
