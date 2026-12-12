package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNotice;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetNoticeMsg {

    @MessageAction(action = RPCAction.getNoticeMsg)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public Long userId;

        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getNoticeMsg)
    public static class Response extends ResponseMessage {
        @MessageField(name = "notis")
        public List<ViewNotice> notices = Lists.newArrayList();
    }

}
