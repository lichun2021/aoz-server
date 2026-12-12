package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChat;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCRefreshTeamChatMessage {

    @MessageAction(action = RPCAction.refreshTeamChatMessage)
    public static class Request extends RequestMessage {
        @MessageField(name = "s", comments = "客户端手机的最后显示的id数")
        public Long startId;

        @MessageField(name = "o", comments = "是不是拉取更老的")
        public Boolean older;
    }

    @MessageAction(action = RPCAction.refreshTeamChatMessage)
    public static class Response extends ResponseMessage {
        @MessageField(name = "chats", comments = "拉取到的历史消息内容")
        public List<ViewChat> chats = Lists.newArrayList();
    }

}
