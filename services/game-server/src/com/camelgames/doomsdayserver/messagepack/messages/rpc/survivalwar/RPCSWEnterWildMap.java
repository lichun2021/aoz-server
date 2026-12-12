package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRallyTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapData;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWEnterData;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWUpdateUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSWEnterWildMap {

    @MessageAction(action = RPCAction.swEnterWildMap, comments = "地格进入地图,类似于游戏服的login操作")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "ed", client = false, comments = "进入地图时的快照数据")
        public ViewSWEnterData enterData;
    }

    @MessageAction(action = RPCAction.swEnterWildMap)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "user_data", client = false)
        public ViewSWUpdateUserData userData;

        @MessageField(name = "trps", client = false)
        public List<ViewTroop> troops;

        @MessageField(name = "abs", client = false)
        public List<ViewAllianceBattleTroop> allianceBattles;
        
        @MessageField(name = "r_trps", client = false)
        public List<ViewRallyTroop> rallyTroops;

        @MessageField(name = "wat", client = false)
        public List<ViewWatcher> watcher;

        @MessageField(name = "alli_nodeId",comments = "联盟主建筑id")
        public Long alliNodeId;

        @MessageField(name = "war_id", client = false)
        public Long warId;
        
        @MessageField(name = "s_t")
        public Long startTime;
        
        @MessageField(name = "e_t")
        public Long endTime;
        
        @MessageField(name = "allis")
        public List<ViewAlliance> alliances = Lists.newArrayList();
        
        @MessageField(name = "all_ss")
        public List<Long> allianceTeeriScores = Lists.newArrayList();
        
        @MessageField(name = "alli_c_i",comments = "显示联盟主城,alliId,level,skin,allianceid....")
        public List<Long> allianceCityInfos = Lists.newArrayList();

        @MessageField(name = "mapData")
        public ViewSWMapData mapData;

    }

}
