package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapBuildingPos;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCGetMiniMapData {
    
    @MessageAction(action = RPCAction.getMiniMapData)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "r_uid", client = false)
        public Long reqUserId;
    }
    
    @MessageAction(action = RPCAction.getMiniMapData)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "mine_p", comments = "所有超级矿的位置描述")
        public List<ViewMapBuildingPos> superMinePos;

        @MessageField(name = "buff_p", comments = "所有buff建筑的位置描述")
        public List<ViewMapBuildingPos> buffBuildingPos;
        
        @MessageField(name = "honor_p", comments = "所有联盟荣誉建筑的位置描述")
        public List<ViewMapBuildingPos> honorBuildingPos;

        @MessageField(name = "heom_p", comments = "所有高能矿的位置描述")
        public List<ViewMapBuildingPos> highEnergeOreMinePos;

        @MessageField(name = "npc4_p", comments = "所有城市废墟的位置描述")
        public List<ViewMapBuildingPos> mapNpc4Pos;
    }
}
