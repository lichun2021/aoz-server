package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKInspireEffect;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKInspire {
    @MessageAction(action = RPCAction.tkInspire)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "aid", client = false)
        public Long allianceId;
        
        @MessageField(name = "act_id", client = false)
        public Long actId;
        
        @MessageField(name = "coin", client = false)
        public Integer coin;
        
        @MessageField(name = "war_id", client = false)
        public Long warId;
        
        @MessageField(name = "va", client = false)
        public ViewLegendAlliInfo viewAlli;

        @MessageField(name = "vu", client = false)
        public ViewLegendUserInfo viewUser;
    }

    @MessageAction(action = RPCAction.tkInspire)
    public static class Response extends CrossResponseMessage {
        
        @MessageField(name = "inr", client = false)
        public RPCTKInspire.Request innerReq;
        
        @MessageField(name = "pay", client = false)
        public Integer pay;
        
        @MessageField(name = "honor", client = false)
        public Integer honor;
        
        @MessageField(name = "ci")
        public Boolean canInspire;
        
        @MessageField(name = "c")
        public Integer cost;

        @MessageField(name = "cnt", comments = "玩家增幅的次数")
        public Integer count;
        
        @MessageField(name = "d_cnt")
        public Integer destroyCount;
        
        @MessageField(name = "e")
        public ViewTKInspireEffect effect;

        @MessageField(name="idx", comments = "充能的配置索引")
        public Integer inspireIndex;
    }
}
