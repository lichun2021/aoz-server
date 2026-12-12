package com.camelgames.doomsdayserver.messagepack.messages.rpc;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCShareCityWarResult {

    @MessageAction(action = RPCAction.shareCityWarResult)
    public static class Request extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;
        @MessageField(name = "p")
        public Integer point;
    }

}
