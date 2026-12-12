package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
public class RPCValleyWarQueryRank {

    @MessageAction(action = RPCAction.valleyWarQueryRank, comments = "查询排行榜 ")
    public static class Request extends RequestMessage {
        
        @MessageField(name = "i", comments = "查询排行榜 ")
        public int index ;
 
    }

    @MessageAction(action = RPCAction.valleyWarQueryRank)
    public static class Response extends ResponseMessage {
         @MessageField(name = "r", comments = "查询排行榜 ")
         public List<ViewAlliance> ranks = Lists.newArrayList(); 
         
         @MessageField(name = "r_t", comments = "查询排行榜 ")
         public List<ViewAlliance> ranksTop4 = Lists.newArrayList(); 
    }
}
