package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCWatchBattle {

    @MessageAction(action = RPCAction.watchBattle)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "x", required = true)
        public int x;
        @MessageField(name = "y", required = true)
        public int y;
        
        @MessageField(name = "lwid", client = false, comments = "蛮荒的warId")
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
        
        @MessageField(name = "rwid", client = false, comments = "吃鸡 warId")
        public Long royalWarId;
        
        @MessageField(name = "sw_nid",comments = "地格争夺的nodeId")
        public Long survivalNodeId;
        
        @MessageField(name = "sw_wid",client = false)
        public Long survivalWarId;
    }

    @MessageAction(action = RPCAction.watchBattle)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "battleData")
        public BattleData battleData;
        @MessageField(name = "x")
        public int x;
        @MessageField(name = "y")
        public int y;
        public int createTime;
        @MessageField(name = "sw_nid",comments = "地格争夺的nodeId")
        public Long survivalNodeId;
        
        @MessageField(name = "inn_req", client = false)
        public RPCWatchBattle.Request innerReq;
    }

}
