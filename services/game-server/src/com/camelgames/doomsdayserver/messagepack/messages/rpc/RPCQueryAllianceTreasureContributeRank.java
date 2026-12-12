package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryAllianceTreasureContributeRank {
    
    @MessageAction(action = RPCAction.allianceTreasureContributeRank)
    public static class Request extends RequestMessage {
    }
    
    @MessageAction(action = RPCAction.allianceTreasureContributeRank)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "ranks", comments = "排行榜数据")
        public List<MessageBase> ranks = Lists.newArrayList();

        @MessageField(name = "s", comments = "自己的排行数据，如果为空表示没有排行")
        public MessageBase selfRank;
        
        @MessageField(name="bo", comments="联盟积分加成")
        public Double bonus;
        
        @MessageField(name="num", comments="付费玩家人数")
        public Integer numbers;
    }
}
