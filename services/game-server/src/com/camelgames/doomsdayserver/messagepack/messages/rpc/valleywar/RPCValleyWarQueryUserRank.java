package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
public class RPCValleyWarQueryUserRank{

    @MessageAction(action = RPCAction.valleyWarQueryUserRank, comments = "查询个人排行榜 ")
    public static class Request extends CrossRequestMessage{
    	@MessageField(name = "actId", client = false)
        public long actId;
    	@MessageField(name = "rankMax", client = false)
    	public int rankMax;
    }

    @MessageAction(action = RPCAction.valleyWarQueryUserRank)
    public static class Response extends CrossResponseMessage {
         @MessageField(name = "r", comments = "查询排行榜 ")
         public List<ViewUserSimple> ranks = Lists.newArrayList(); 
         
         @MessageField(name = "s_r")
         public ViewUserSimple selfRank;
         
         @MessageField(name = "m_r" ,comments = "自己的排行 如果为空则是没有进入排行" )
         public Integer myRank;
    }
}
