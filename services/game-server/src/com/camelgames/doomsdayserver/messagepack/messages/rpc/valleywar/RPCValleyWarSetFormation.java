package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyNodeUserInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCValleyWarSetFormation {

    @MessageAction(action = RPCAction.valleyWarSetFormation, comments = "设置防守阵容")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "n", comments = "防守的位置标识")
        public int nodeId;

        @MessageField(name = "soldiers", comments = "派出的士兵")
        public List<Integer> soldiers;

        @MessageField(name = "f_id", comments = "战机id")
        public Long fighterId;

        @MessageField(name = "techs", client = false)
        public List<Integer> techs = Lists.newArrayList();
        
        @MessageField(name = "joinTime", client = false)
        public long joinTime = Time.nowLong();
        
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
        @MessageField(name = "s_n", comments = "是否是驻扎部队到节点")
        public boolean setNode;
        
        @MessageField(name = "u_bflist",comments = "是否更新bufflist")
        public boolean updateBuffList;
        
        @MessageField(name = "t_p_l", client = false)
        public List<Integer> titanPowerList = Lists.newArrayList();

        @MessageField(name = "f_p", client = false)
        public int fighterPower;

        @MessageField(name = "fighter_b_i", client = false, comments = "进攻方飞行单位技能")
        public List<Integer> fighterBattleInfo;

        @MessageField(name = "fighter_a_l", client = false)
        public Integer fighterAdvanceLevel;

        @MessageField(name = "fighter_s_g", client = false)
        public Integer fighterSkinGid;
    }
    
    @MessageAction(action = RPCAction.valleyWarSetFormation)
    public static class Response extends CrossResponseMessage{

        @MessageField(name = "inr", client = false)
        public RPCValleyWarSetFormation.Request innerReq;
        
        @MessageField(name = "n_i", comments = "防守数据")
        public List<ViewValleyNodeUserInfo> nodeInfo = Lists.newArrayList();
        
    }
    
    
}
