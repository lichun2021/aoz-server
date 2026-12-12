package com.camelgames.doomsdayserver.messagepack.messages.rpc.combinerealm;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDoCombineRealmRecallTroops {

    @MessageAction(action = RPCAction.doCombineRealmRecallTroops, internal = true)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.crossLabaTicker, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "msg")
        public String msg;
    }

}
