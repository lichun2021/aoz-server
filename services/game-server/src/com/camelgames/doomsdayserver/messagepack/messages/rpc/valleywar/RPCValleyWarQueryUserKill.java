package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewValleyUserKill;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
public class RPCValleyWarQueryUserKill{

    @MessageAction(action = RPCAction.valleyWarQueryUserKill, comments = "查询个人杀敌数 ")
    public static class Request extends CrossRequestMessage{
    	@MessageField(name = "warId")
        public long warId;
    	@MessageField(name = "de_warid")
    	public long defendWarId;
    }

    @MessageAction(action = RPCAction.valleyWarQueryUserKill)
    public static class Response extends CrossResponseMessage {
         @MessageField(name = "r", comments = "进攻方排行")
         public List<ViewValleyUserKill> ranks = Lists.newArrayList();
         
         @MessageField(name = "m_r" ,comments = "自己的排行 如果为空则是没有进入排行" )
         public Integer myRank;
         
         @MessageField(name = "t_a_c",comments = "参与进攻人数")
         public Integer totalAttackCount;
    }
}
