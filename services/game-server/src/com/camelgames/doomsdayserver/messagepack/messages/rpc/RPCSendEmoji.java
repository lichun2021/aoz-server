package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSendEmoji {
    
    @MessageAction(action = RPCAction.sendEmoji)
    public static class Request extends RequestMessage {
        @MessageField(name = "t")
        public int type;
        @MessageField(name = "g")
        public int gid;
        @MessageField(name = "tid")
        public Long topicId;
        @MessageField(name = "recv")
        public Long receiver;
        @MessageField(name = "group_id")
        public Long groupId;
    }
    
    @MessageAction(action = RPCAction.sendEmoji)
    public static class Response extends ResponseMessage {
        @MessageField(name = "c")
        public ViewTopicComment comment;
        
        @MessageField(name = "tid")
        public Long topicId;
    }
}
