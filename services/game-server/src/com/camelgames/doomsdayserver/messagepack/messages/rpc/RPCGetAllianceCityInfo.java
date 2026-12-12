package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceCityInfo {

    @MessageAction(action = RPCAction.getAllianceCityInfo)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceCityInfo)
    public static class Response extends ResponseMessage {
        @MessageField(name = "bid")
        public Long buildingId;
        @MessageField(name = "x")
        public Integer x;
        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "f_e", comments = "联盟旗帜的皮肤，如果为空或者0表示没有皮肤")
        public Integer flagEffect;
    }

}
