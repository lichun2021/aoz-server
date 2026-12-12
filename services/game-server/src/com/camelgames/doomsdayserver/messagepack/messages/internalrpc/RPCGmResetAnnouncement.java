package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmResetAnnouncement {

    @MessageAction(action = RPCAction.gmResetAnnouncement, internal = true)
    public static class Request extends RequestMessage {

        @MessageField(name = "v1")
        public long allianceId;

        @MessageField(name = "v2")
        public int hour;

    }

    @MessageAction(action = RPCAction.gmResetAnnouncement, internal = true)
    public static class Response extends ResponseMessage {

        @MessageField(name = "desc")
        public String desc = "success";

    }

}
