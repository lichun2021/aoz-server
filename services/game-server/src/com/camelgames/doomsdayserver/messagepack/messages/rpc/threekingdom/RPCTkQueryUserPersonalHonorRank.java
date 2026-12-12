package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTkQueryUserPersonalHonorRank {

    @MessageAction(action = RPCAction.tkQueryUserPersonalHonorRank, comments = "查询个人排行榜 ")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.tkQueryUserPersonalHonorRank)
    public static class Response extends ResponseMessage {
         @MessageField(name = "r", comments = "查询排行榜 ")
         public List<ViewUserSimple> ranks = Lists.newArrayList(); 
         
         @MessageField(name = "s_r")
         public ViewUserSimple selfRank;
         
         @MessageField(name = "m_r" ,comments = "自己的排行 如果为空则是没有进入排行" )
         public Integer myRank;
    }
}
