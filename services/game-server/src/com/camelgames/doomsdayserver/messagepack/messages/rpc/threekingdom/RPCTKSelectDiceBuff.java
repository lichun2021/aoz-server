package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKWarFormation;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKSelectDiceBuff {

    @MessageAction(action = RPCAction.tkSelectDiceBuff)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "war_id")
        public long warId;

        @MessageField(name = "alli_id", client = false)
        public long alliId;
        
        @MessageField(name = "def_alli_id",comments = "防守联盟id")
        public long defendAlliId;
        
        @MessageField(name = "node_id",comments = "格子nodeid")
        public int nodeId;
        
        @MessageField(name = "act_id",client = false)
        public long actId;
        
        @MessageField(name = "s_b_gid", comments = "选择的buffGid")
        public int selectBuffGid;
    }

    @MessageAction(action = RPCAction.tkSelectDiceBuff)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCTKSelectDiceBuff.Request innerReq;
        
        @MessageField(name = "f", comments = "节点信息")
        public ViewTKWarFormation warFormation;
        
        @MessageField(name = "c_soldiers", comments = "当前士兵")
        public List<Integer> curSoldiers;
        
        @MessageField(name = "dice_b_gids", comments = "玩家当前加成的所有buffgid,不包含紧急治疗和众志成城")
        public List<Integer> diceBuffGids;
        
        @MessageField(name = "h_sols",comments = "紧急治疗恢复的伤兵")
        public List<Integer> healSoldiers;
        
        @MessageField(name = "a_sols", comments = "众志成城增加的士兵")
        public List<Integer> addSoldiers;
        
        @MessageField(name = "score",comments = "得分")
        public int score;
        
        @MessageField(name = "power")
        public Integer power;
    }
}
