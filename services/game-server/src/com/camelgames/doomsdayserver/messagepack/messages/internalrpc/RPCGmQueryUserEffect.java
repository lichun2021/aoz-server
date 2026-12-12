package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGmQueryUserEffect {
    @MessageAction(action = RPCAction.gmQueryUserEffect, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "uid")
        public long userId;

        @MessageField(name = "t")
        public int type; //type=0表示查看每种来源的属性， type=1表示把属性按照来源分类
              
    }
    @MessageAction(action = RPCAction.gmQueryUserEffect, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "resultList")
        public List<String> resultList = Lists.newArrayList();
    }
}
