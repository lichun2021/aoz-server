package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKAllianceField;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCTKFieldInfo {
    
    @MessageAction(action = RPCAction.tkFieldInfo, comments = "战场信息")
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public long warId;
    }
    
    @MessageAction(action = RPCAction.tkFieldInfo, comments = "战场信息")
    public static class Response extends ResponseMessage {
        @MessageField(name = "enm")
        public List<ViewTKAllianceField> enemies = Lists.newArrayList();
        
        @MessageField(name = "c_a")
        public boolean canAttack;
        
        @MessageField(name = "c_soldiers", comments = "当前士兵")
        public List<Integer> curSoldiers;
        
        @MessageField(name = "k_soldiers", comments = "击杀士兵")
        public List<Integer> killSoldiers;
        
        @MessageField(name = "a_soldiers", comments = "所有的士兵")
        public List<Integer> allSoldiers;

        @MessageField(name = "spy_count", comments = "侦察次数")
        public Integer spyCount;

        @MessageField(name = "ope_node_id", comments = "操作节点，包括翻格子和进攻，defendAllianceId*1000 + nodeId")
        public long operateNodeId;

        @MessageField(name = "spy_t_t", comments = "侦察次数")
        public Integer spyTotalTimes;
        
        @MessageField(name = "spy_n")
        public Integer spyNeed;

        @MessageField(name = "ins" , comments = "鼓舞信息")
        public Integer inspire;

        @MessageField(name = "des")
        public Integer destroy;
        
        @MessageField(name = "buff_l")
        public List<Integer> buffList;
        
        @MessageField(name = "o_d_c", comments = "开启幸运骰子次数")
        public Integer openDiceCount;
        
        @MessageField(name = "dice_b_gids", comments = "玩家当前加成的所有buffgid,不包含紧急治疗和众志成城")
        public List<Integer> diceBuffGids;
        
        @MessageField(name = "win_c",comments = "连胜次数")
        public Integer winCount;
        
        @MessageField(name = "s_i_c", comments = "能量风暴道具使用次数")
        public Integer stormItemCount;
        
        @MessageField(name = "r_c", comments = "复活使用次数")
        public Integer reviveCount;
        
        @MessageField(name = "power")
        public Integer power;
    }
}
