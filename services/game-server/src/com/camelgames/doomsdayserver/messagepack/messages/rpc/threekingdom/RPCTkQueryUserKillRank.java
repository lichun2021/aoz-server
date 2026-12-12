package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTkUserKillList;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCTkQueryUserKillRank {

    @MessageAction(action = RPCAction.tkQueryUserKillRank, comments = "查询个人杀敌数 ")
    public static class Request extends RequestMessage {
    	@MessageField(name = "warId", comments = "当前查询战场的Id")
        public long warId;



    }

    @MessageAction(action = RPCAction.tkQueryUserKillRank)
    public static class Response extends ResponseMessage {
         @MessageField(name = "r_s", comments = "三个联盟对应的杀敌排行")
         public List<ViewTkUserKillList> ranks = Lists.newArrayList();
         
         @MessageField(name = "m_r" ,comments = "自己的排行 如果为空则是没有进入排行" )
         public Integer myRank;
         
    }
}
