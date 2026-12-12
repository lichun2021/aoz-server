package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCIntimacyZombiePet {
    @MessageAction(action = RPCAction.intimacyZombiePet)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid", required = true)
        public Integer gid;
        
        @MessageField(name = "type",required = true)
        public Integer type;// 1 : 免费剧情 2 触碰 3 送礼 4 问答
        
        @MessageField(name = "to_pos")
        public Integer toughPos;//触碰位置
        
        @MessageField(name = "items")
        public List<Integer> items;//送礼道具
    }
}
