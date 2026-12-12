package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarSpy;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarNodeInfo {

    @MessageAction(action = RPCAction.valleyWarNodeInfo, comments = "战场节点信息查看")
    public static class Request extends RequestMessage {
        
        @MessageField(name = "n", comments = "节点id")
        public int nodeId ;
        
        @MessageField(name = "war_id")
        public long warId ; 
        
    }

    @MessageAction(action = RPCAction.valleyWarNodeInfo)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "l")
        public List<ViewValleyWarSpy> list = Lists.newArrayList();

    }

}
