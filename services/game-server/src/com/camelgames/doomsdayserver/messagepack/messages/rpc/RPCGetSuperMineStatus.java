package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetSuperMineStatus {
    @MessageAction(action = RPCAction.getSuperMineStatus)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getSuperMineStatus)
    public static class Response extends ResponseMessage {
        @MessageField(name = "cd_wc")
        public int woodMindCdCount; // 木场cd数量
        @MessageField(name = "cd_sc")
        public int stoneMindCdCount; // 石矿cd数量
        @MessageField(name = "cd_ic")
        public int ironMindCdCount; // 铁矿cd数量
        @MessageField(name = "cd_fc")
        public int foodMindCdCount; // 农场cd数量
    }
}
