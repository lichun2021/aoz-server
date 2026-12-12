package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCUseItemOneKey
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseItemOneKey.java
 * @Description: 一键使用道具消息
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-01-04
 */
public class RPCUseItemOneKey {

    @MessageAction(action = RPCAction.useItemOneKey)
    public static class Request extends RequestMessage {
        /**
         * gid,level,count
         */
        @MessageField(name = "is")
        public List<Integer> items;
    }

    @MessageAction(action = RPCAction.useItemOneKey)
    public static class Response extends ResponseMessage {
        /**
         * 仅仅是用于客户端显示的字段,不用做其他逻辑
         */
        @MessageField(name = "ex")
        public Object extData;
    }

}
