package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCForbidWarChatOp {

    @MessageAction(action = RPCAction.doForbidWarChatOp, comments = "战场聊天禁言操作")
    public static class Request extends RequestMessage {

        @MessageField(name = "o_t", comments = "0:查询  1:设置禁言  2:解除禁言")
        public Integer opType;

        @MessageField(name = "w_t", comments = "0:巅峰 1:秘境")
        public Integer warType;

        @MessageField(name = "w_id")
        public Long warId;

    }

    @MessageAction(action = RPCAction.doForbidWarChatOp, comments = "战场聊天禁言操作")
    public static class Response extends ResponseMessage {

        @MessageField(name = "s", comments = "0:可以发言  1:禁言")
        public Integer status;

    }

}
