package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGoogleCloudTranslate {

    @MessageAction(action = RPCAction.googleCloudTranslate)
    public static class Request extends RequestMessage {

        @MessageField(name = "ct")
        public long chatType; // 1.世界话题 2.世界话题评论 3.联盟聊天 4.联盟公告 5.邮件 6.秘境，7 远征

        @MessageField(name = "ci")
        public long chatId;

    }

    @MessageAction(action = RPCAction.googleCloudTranslate)
    public static class Response extends ResponseMessage {

        @MessageField(name = "txt")
        public String txt;

        @MessageField(name = "ct")
        public long chatType; // 1.世界话题 2.世界话题评论 3.联盟聊天

        @MessageField(name = "ci")
        public long chatId;

    }

}
