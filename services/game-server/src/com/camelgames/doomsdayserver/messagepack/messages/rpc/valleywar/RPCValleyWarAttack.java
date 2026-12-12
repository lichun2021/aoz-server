package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCValleyWarAttack {

    @MessageAction(action = RPCAction.valleyWarAttack, comments = "进攻")
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "war_id", comments = "进攻位置标识")
        public long warId;

        @MessageField(name = "n", comments = "进攻位置标识")
        public int nodeId;

        @MessageField(name = "soldiers", comments = "派出的士兵")
        public List<Integer> soldiers;

        @MessageField(name = "actId", client = false)
        public long actId;// 索引,活动Id

        @MessageField(name = "alliId", client = false ,comments = "进攻的联盟Id")
        public long alliId;// 索引

        @MessageField(name = "techs", client = false)
        public List<Integer> techs = Lists.newArrayList();

        @MessageField(name = "joinTime", client = false)
        public long joinTime = Time.nowLong();

        @MessageField(name = "va", client = false)
        public ViewLegendAlliInfo viewAlli;

        @MessageField(name = "item_id")
        public Integer itemId;

        @MessageField(name = "titan_b_i", client = false, comments = "进攻方泰坦的技能数据")
        public List<Integer> titanBattleInfo;

        @MessageField(name = "titan_s_i", client = false, comments = "进攻方泰坦的皮肤信息")
        public List<Integer> titanSkinInfo;
        
    }

    @MessageAction(action = RPCAction.valleyWarAttack, comments = "进攻")
    public static class Response extends CrossResponseMessage {


        @MessageField(name = "inr", client = false)
        public RPCValleyWarAttack.Request innerReq;

        @MessageField(name = "l_s", comments = "损失士兵")
        public Integer lostSoldiers;

        @MessageField(name = "k_s", comments = "击杀士兵")
        public Integer killSoldiersCount;

        @MessageField(name = "score", comments = "战斗积分")
        public Integer warScore;
        
        @MessageField(name = "nodeScore", comments = "据点积分")
        public Integer nodeScore;

        @MessageField(name = "win")
        public Boolean isAttackerWin;

        @MessageField(name = "node_id")
        public int nodeId;

        @MessageField(name = "war_id")
        public long warId;

        @MessageField(name = "c_soldiers", comments = "当前士兵")
        public List<Integer> curSoldiers;

        @MessageField(name = "k_soldiers", comments = "击杀士兵")
        public List<Integer> killSoldiers;

        @MessageField(name = "a_soldiers", comments = "所有的士兵")
        public List<Integer> allSoldiers;

        @MessageField(name = "r_id", comments = "reportId")
        public long reportId;

        @MessageField(name = "i_l_c", comments = "攻击道具剩余使用次数")
        public List<Integer> itemLeftCount;

        @MessageField(name = "d_b_i")
        public int defenceBuffId;
        
        @MessageField(name = "i_s", comments = "道具得分")
        public Integer itemScore;
        
        @MessageField(name = "k_s_s", comments = "杀敌得分")
        public Integer killSoliderScore;
        
        @MessageField(name = "b_i_s", comments = "破除道具积分")
        public Integer breakItemScore;
        
        @MessageField(name = "cur_power",comments = "当前战力")
        public Integer currentPower;
        
        @MessageField(name = "n_soldiers", comments = "节点当前士兵")
        public List<Integer> nodeSoldiers;
        
        @MessageField(name = "n_power")
        public int nodePower;
    }
}
