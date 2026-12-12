package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCRWQueryRule {

    @MessageAction(action = RPCAction.rwQueryRule, comments = "吃鸡-查询积分规则")
    public static class Request extends RequestMessage {
    	 @MessageField(name = "b_s")
         public int battleStage;
    }

    @MessageAction(action = RPCAction.rwQueryRule)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s")
        public List<List<String>> score = Lists.newArrayList();
        
    }

}
