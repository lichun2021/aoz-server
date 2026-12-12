package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDoAssistantOp {

    @MessageAction(action = RPCAction.doAssistantOp, comments = "小助手")
    public static class Request extends RequestMessage {
        @MessageField(name = "o_t", comments = "1:查询 2:修改")
        public int opType; // 1:查询 2:修改
        @MessageField(name = "l", comments = "修改小助手展示各个功能的状态")
        public List<Integer> assistantList = Lists.newArrayList();;
    }

    @MessageAction(action = RPCAction.doAssistantOp)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public List<Integer> assistantList = Lists.newArrayList();;
    }

}
