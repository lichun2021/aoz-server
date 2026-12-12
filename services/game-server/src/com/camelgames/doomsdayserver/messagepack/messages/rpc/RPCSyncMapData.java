package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSyncMapData {

    @MessageAction(action = RPCAction.syncMapData)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "x", required = true)
        public int x;
        @MessageField(name = "y", required = true)
        public int y;
        @MessageField(name = "need_castle")
        public Boolean needCastle; // 客户端需要获取自己城堡的大地图数据
        
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.syncMapData)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "mapData")
        public ViewMapData mapData;
    }
}
