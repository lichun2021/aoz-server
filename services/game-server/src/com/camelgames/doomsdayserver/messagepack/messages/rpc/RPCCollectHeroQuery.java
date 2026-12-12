package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCCollectHeroQuery {

    @MessageAction(action = RPCAction.collectHeroQuery)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.collectHeroQuery)
    public static class Response extends ResponseMessage {
        @MessageField(name = "rec")
        public int recordProgress;
        @MessageField(name = "rec_max")
        public int recordMax;
        @MessageField(name = "act")
        public int actionProgress;
        @MessageField(name = "act_max")
        public int actionMax;
        @MessageField(name = "tips")
        public Integer[] tips;
    }
}
