package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCJoinAlliBattle {
    @MessageAction(action = RPCAction.joinAlliBattle)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "sd", client = false)
        public List<Integer> soldiers;
        @MessageField(name = "techs", client = false)
        public List<Integer> techs;
        @MessageField(name = "city_lvl", client = false)
        public Integer cityLevel;

        @MessageField(name = "magics", client = false)
        public List<Integer> magics;
        
        @MessageField(name = "titan_b_i", client = false)
        public List<Integer> titanBattleInfo;
        
        @MessageField(name = "titan_s_b_i", client = false)
        public List<Integer> titanSkinBattleInfo;
        
        @MessageField(name = "arm_b_i", client = false)
        public List<Integer> armamentBattleInfo;

        @MessageField(name = "fighter_t", client = false)
        public List<Integer> fighterTech;

        @MessageField(name = "fighter_b_i", client = false)
        public List<Integer> fighterBattleInfo;

        @MessageField(name = "fighter_a_l", client = false)
        public List<Integer> fighterAdvanceLevels;

        @MessageField(name = "fighter_s_g", client = false)
        public List<Integer> fighterSkinGid;
    }

    @MessageAction(action = RPCAction.joinAlliBattle)
    public static class Response extends AlliBattleResponseMessage {

        @MessageField(name = "data")
        public ViewAlliBattleUpdataUserData userData;

        @MessageField(name = "inner_req", client = false)
        public RPCJoinAlliBattle.Request innerReq;

        @MessageField(name = "uid")
        public Long joinUserId;

        @MessageField(name = "war_id", client = false)
        public Long warId;

        @MessageField(name = "a_id", client = false)
        public Long allianceId;

        @MessageField(name = "empire_war_id", client = false)
        public Long empireWarId;
    }

}
