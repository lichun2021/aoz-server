package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUnWatchBattle {
    @MessageAction(action = RPCAction.unwatchBattle)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "x", required = true)
        public int x;
        @MessageField(name = "y", required = true)
        public int y;
        
        @MessageField(name = "lwid", client = false)
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
        
        @MessageField(name = "rwid", client = false, comments = "吃鸡warId")
        public Long royalWarId;
        
        @MessageField(name = "sw_nid",comments = "地格争夺的nodeId")
        public Long survivalNodeId;
        
        @MessageField(name = "sw_wid",client = false)
        public Long survivalWarId;
    }
}
