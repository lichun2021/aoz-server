package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryImageText {

    @MessageAction(action = RPCAction.queryImageText)
    public static class Request extends RequestMessage {

        @MessageField(name = "activity_id")
        public Long activityId;

    }

    @MessageAction(action = RPCAction.queryImageText)
    public static class Response extends ResponseMessage {

        @MessageField(name = "c")
        public String content;

        @MessageField(name = "j")
        public List<String> jumpIds = Lists.newArrayList();
        
        @MessageField(name = "j_l")
        public List<String> jumpLinks = Lists.newArrayList();
    }

}
