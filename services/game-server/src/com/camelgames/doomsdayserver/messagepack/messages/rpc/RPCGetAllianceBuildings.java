package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceFlagRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuffBuildingEffect;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuffBuildingNodeSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewResourceNodeSimple;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetAllianceBuildings {

    @MessageAction(action = RPCAction.getAllianceBuildings)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceBuildings)
    public static class Response extends ResponseMessage {
        @MessageField(name = "buildings")
        public List<ViewAllianceBuilding> buildings = new ArrayList<ViewAllianceBuilding>();
        @MessageField(name = "flags")
        public List<ViewAllianceFlagRank> flags = new ArrayList<ViewAllianceFlagRank>();
        @MessageField(name = "flags_b")
        public List<ViewAllianceBuilding> burnTo0Buildings = Lists.newArrayList();
        @MessageField(name = "terr")
        public int territoryCount;
        @MessageField(name = "flag_c")
        public int flagCount;
        @MessageField(name = "total")
        public Integer superResourceTotalNum;
        @MessageField(name = "recover_n")
        public Integer superResourceRecoverNum;
        @MessageField(name = "full_n")
        public Integer superResourceFullNum;
        @MessageField(name = "farm_n")
        public Integer superResourceCanFarmNum;
        @MessageField(name = "super_n")
        public List<ViewResourceNodeSimple> superResourceList;

        @MessageField(name = "super_n_r")
        public List<ViewResourceNodeSimple> recoverSuperResourceList;
        
//        @MessageField(name = "o_super_n")
//        public List<ViewResourceNodeSimple> overlapSuperResourceList;
        
        @MessageField(name = "buf_b_tc")
        public int buffBuildingTotalCount;
        @MessageField(name = "buf_b_te_l")
        public List<ViewBuffBuildingEffect> buffBuildingTotalEffectList;
        @MessageField(name = "buf_b_l")
        public List<ViewBuffBuildingNodeSimple> buffBuildingList ;

        @MessageField(name = "t_n")
        public List<ViewResourceNodeSimple> treasureList;
        @MessageField(name = "tcfn")
        public Integer treasureCanFarmNum;
        @MessageField(name = "trtn")
        public Integer treasuresResourceTotalNum = 0;
        @MessageField(name = "trfn")
        public Integer treasuresResourceFullNum = 0;
    }
}
