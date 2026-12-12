package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetReinforceTroop {

    @MessageAction(action = RPCAction.getReinforceTroop)
    public static class Request extends CrossRequestMessage {
        
        @MessageField(name = "lwid", client = false, comments = "蛮荒warId")
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
        
        @MessageField(name = "rwid", client = false, comments = "吃鸡warId")
        public Long royalWarId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getReinforceTroop)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "trp")
        public List<ViewTroop> troops = new ArrayList<ViewTroop>();
        @MessageField(name = "inner_req", client = false)
        public RPCGetReinforceTroop.Request innerReq;
    }

}
