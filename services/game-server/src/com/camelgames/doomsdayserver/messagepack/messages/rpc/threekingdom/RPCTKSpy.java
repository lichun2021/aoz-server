package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKSpy;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKSpy {
    
    @MessageAction(action = RPCAction.tkSpy)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "war_id")
        public long warId;
        
        @MessageField(name = "alliId")
        public long alliId;
        
        @MessageField(name = "n")
        public int nodeId;
        
        @MessageField(name = "actId", client = false)
        public Long actId;
        
        @MessageField(name = "atk_alliId", client = false)
        public Long atkAlliId;
        
        @MessageField(name = "c", client = false, comments = "已侦察次数")
        public Integer count;
        
        @MessageField(name = "c_c", client = false, comments = "拥有点卷数量")
        public Integer coinCount;
        
    }
    
    @MessageAction(action = RPCAction.tkSpy)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCTKSpy.Request innerReq;
        
        @MessageField(name = "v")
        public ViewTKSpy view;
        
        @MessageField(name = "add_s")
        public Integer addScore;
        
        @MessageField(name = "cost")
        public Integer cost;
        
        @MessageField(name = "node_id")
        public Integer nodeId;
    }
    
}
