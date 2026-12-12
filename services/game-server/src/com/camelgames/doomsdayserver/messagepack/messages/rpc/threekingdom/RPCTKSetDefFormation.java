package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKDefFormation;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCTKSetDefFormation {

    @MessageAction(action = RPCAction.tkSetDefFormation, comments = "设置防守阵容")
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "soldiers", comments = "派出的士兵")
        public List<Integer> soldiers;

        @MessageField(name = "f_id", comments = "战机id")
        public Long fighterId;

        @MessageField(name = "techs", client = false)
        public List<Integer> techs = Lists.newArrayList();
        
        @MessageField(name = "va", client = false)
        public ViewLegendAlliInfo viewAlli;

        @MessageField(name = "vu", client = false)
        public ViewLegendUserInfo viewUser;
        
        @MessageField(name = "act_id", client = false)
        public Long actId;

        @MessageField(name = "alli_id", client = false)
        public Long alliId;

        @MessageField(name = "titan_b_i", client = false, comments = "进攻方泰坦的技能数据")
        public List<Integer> titanBattleInfo;

        @MessageField(name = "titan_s_i", client = false, comments = "进攻方泰坦的皮肤信息")
        public List<Integer> titanSkinInfo;
        
        @MessageField(name = "buff_l", client = false)
        public List<Integer> buffList = Lists.newArrayList();
        
        @MessageField(name = "t_p_l", client = false)
        public List<Integer> titanPowerList = Lists.newArrayList();

        @MessageField(name = "fighter_p", client = false)
        public int fighterPower;

        @MessageField(name = "fighter_b_i", client = false)
        public List<Integer> fighterBattleInfo;

        @MessageField(name = "fighter_a_l", client = false)
        public Integer fighterAdvanceLevel;

        @MessageField(name = "fighter_s_g", client = false)
        public Integer fighterSkinGid;
    }
    
    @MessageAction(action = RPCAction.tkSetDefFormation)
    public static class Response extends CrossResponseMessage{

        @MessageField(name = "inr", client = false)
        public RPCTKSetDefFormation.Request innerReq;
        
        @MessageField(name = "f")
        public ViewTKDefFormation fa;
    }
}
