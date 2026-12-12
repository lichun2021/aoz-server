package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCGetSmallMapData {

    @MessageAction(action = RPCAction.getSmallMapData, comments = "获取小地图数据")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "lwid", client = false, comments = "蛮荒warId")
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
        
        @MessageField(name = "rwid", client = false, comments = "吃鸡warId")
        public Long royalWarId;

        @MessageField(name = "rwfb", client = false, comments = "吃鸡官方付费内挂")
        public Boolean royalWarFindBoss;
        
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getSmallMapData)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "users")
        public List<Integer> userData; // 盟友数据二元组, 前两位是盟主x,y
        @MessageField(name = "buildings")
        public List<Integer> buildingData; // 联盟建筑四元组
        @MessageField(name = "npcs")
        public List<Integer> npcData; // NPC数据
        
        @MessageField(name = "ed")
        public List<Integer> enemyData; // 其他服玩家数据,二元组
        @MessageField(name = "od")
        public List<Integer> otherData; // 本服其他玩家数据
        @MessageField(name = "top")
        public List<Integer> top10;
        
        
        @MessageField(name = "rd")
        public List<Integer> resourceData; // 远征用  资源点数据

        @MessageField(name = "inr", client = false)
        public RPCGetSmallMapData.Request innerReq;
        @MessageField(name = "svr_id")
        public Integer serverId;

        /* AOZ最开始准备在小地图上能够看到超级矿和buff点，所以做了全图数据，实际上线没有使用
        @MessageField(name = "mine") //每一个int 都是一个坐标，公式是 y * mapWidth + x
        public List<Integer> superMineData;
        
        @MessageField(name = "buff_b") //每一个int 都是一个坐标，公式是 y * mapWidth + x
        public List<Integer> buffBuildingData;
        */
    }
}
