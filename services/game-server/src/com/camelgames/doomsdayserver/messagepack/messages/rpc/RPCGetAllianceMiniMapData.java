package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBuildingPos;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapBuildingPos;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.ArrayList;
import java.util.List;

public class RPCGetAllianceMiniMapData {
    
    @MessageAction(action = RPCAction.getAllianceMiniMapData)
    public static class Request extends CrossRequestMessage {
    }
    
    @MessageAction(action = RPCAction.getAllianceMiniMapData)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "a_p", comments = "盟友坐标, 每一个int是x,y组合, 公式是 y * 1200 + x")
        public List<Integer> allyPos;

        @MessageField(name = "s_p", comments = "自己坐标")
        public Integer selfPos;

        @MessageField(name = "c_p", comments = "盟主坐标")
        public Integer allianceChiefPos;

        @MessageField(name = "building_p", comments = "所有联盟建筑位置描述")
        public List<ViewAllianceBuildingPos> allianceBuildingPos;
        
        @MessageField(name = "carnival_p", comments = "联盟争夺殿的位置描述")
        public List<ViewMapBuildingPos> carnivalBuildingPos;
        @MessageField(name = "server_id")
        public Integer serverId = ConstantConfig.server_id;

        public void addAllianceBuildingPos(int gid, int pos, boolean inTerritory) {
            if (allianceBuildingPos == null) {
                allianceBuildingPos = new ArrayList<ViewAllianceBuildingPos>();
            }
            ViewAllianceBuildingPos view = null;
            for (ViewAllianceBuildingPos v : allianceBuildingPos) {
                if (v.gid == gid) {
                    view = v;
                    break;
                }
            }
            if (view == null) {
                view = new ViewAllianceBuildingPos();
                allianceBuildingPos.add(view);
            }
            view.gid = gid;
            if (inTerritory) {
                if (view.inPosList == null) {
                    view.inPosList = new ArrayList<>();
                }
                view.inPosList.add(pos);
            } else {
                if (view.outPosList == null) {
                    view.outPosList = new ArrayList<>();
                }
                view.outPosList.add(pos);
            }
        }
    }
}
