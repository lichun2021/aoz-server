package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAutomaticKMLog;
import com.google.common.collect.Lists;

public class RPCAutomaticKillMonsterLog {
    @MessageAction(action = RPCAction.automaticKillMonsterlog, comments = "自动打怪log")
    public static class Request extends RequestMessage {

        @MessageField(name = "cate", required = true, comments = "开始自动打怪log")
        public Integer type; // 1：开始打怪 2:使用道具 3:查看log

        @MessageField(name = "soldiers", comments = "道具使用log")
        public List<Integer> items = Lists.newArrayList();

    }
    
    @MessageAction(action = RPCAction.automaticKillMonsterlog)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "list")
        public  List<ViewAutomaticKMLog> list = Lists.newArrayList();
         
    }

}

