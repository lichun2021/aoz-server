package com.camelgames.doomsdayserver.messagepack.messages.rpc.battlechat;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTopicComment;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTranslateBattleChatTopicComment {
    
    @MessageAction(action = RPCAction.translateBattleChatComment)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "cid", client = false)
        public long chatId;
        @MessageField(name = "lan", client = false)
        public int language;
        @MessageField(name = "sid", client = false)
        public int sid;
    }

    @MessageAction(action = RPCAction.translateBattleChatComment)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCTranslateBattleChatTopicComment.Request innerReq;
        @MessageField(name = "c")
        public ViewTopicComment comment;
        @MessageField(name = "tran_succ", client = false)
        public boolean tranlateSucc;
        @MessageField(name = "ct")
        public int chatType;
    }
}
