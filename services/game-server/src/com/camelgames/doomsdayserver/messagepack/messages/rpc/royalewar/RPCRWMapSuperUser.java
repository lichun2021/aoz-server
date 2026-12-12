package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWMapSuperUser {
    @MessageAction(action = RPCAction.rwMapSuperUser)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.rwMapSuperUser)
    public static class Response extends ResponseMessage {
        @MessageField(name = "ms_et")
        public int mapSuperUserEndTime;
    }
}
