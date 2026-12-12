package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCHealZombiePet {
    @MessageAction(action = RPCAction.healZombiePet)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid", required = true)
        public Integer gid;
        
        @MessageField(name = "type",required = true)
        public Integer type;// 1 : 免费治疗 2 黄金治疗 3 仪器治疗
        
        @MessageField(name = "items")
        public List<Integer> items;//
    }
}
