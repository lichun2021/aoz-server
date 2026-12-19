package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTitanSkillStarUp {

    @MessageAction(action = RPCAction.titanSkillStarUp)
    public static class Request extends RequestMessage {
        @MessageField(name = "sgid", required = true)
        public int skillGid;
    }

    @MessageAction(action = RPCAction.titanSkillStarUp)
    public static class Response extends ResponseMessage {
        @MessageField(name = "sgid")
        public int skillGid;

        @MessageField(name = "star")
        public int star;
    }
}
