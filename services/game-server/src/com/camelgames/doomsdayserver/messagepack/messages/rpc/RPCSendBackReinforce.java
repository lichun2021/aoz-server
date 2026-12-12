package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSendBackReinforce {

    @MessageAction(action = RPCAction.sendBackReinforce, comments = "遣返协防部队")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "troopId", required = true)
        public Long troopId;
        @MessageField(name = "userId", required = true, comments = "废弃")
        public Long userIdNoUse;
        
        @MessageField(name = "lwid", client = false, comments = "蛮荒warId")
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
        
        @MessageField(name = "rwid", client = false, comments = "吃鸡warId")
        public Long royalWarId;

        @MessageField(name = "swid", client = false, comments = "地格争夺warId")
        public Long survivalWarId;
    }

    @MessageAction(action = RPCAction.sendBackReinforce)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "reinforce")
        public List<ViewReinforceTroop> reinforce;
        
        @MessageField(name = "inner_req", client = false)
        public RPCSendBackReinforce.Request innerReq;
    }
/*
    public static class ReinforceTroopMessage extends MessageBase{
    	@MessageField(name = "id")
    	public Long id;
    	@MessageField(name = "userId")
    	public Long userId;
    	@MessageField(name = "userName")
    	public String userName;
    	@MessageField(name = "soldiers")
    	public List<Integer> soldiers;
    }
    */
}
