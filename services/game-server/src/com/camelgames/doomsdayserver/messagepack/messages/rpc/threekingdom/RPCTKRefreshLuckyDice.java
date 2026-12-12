package com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKWarFormation;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCTKRefreshLuckyDice {

    @MessageAction(action = RPCAction.tkRefreshLuckyDice)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "war_id")
        public long warId;

        @MessageField(name = "alli_id", client = false)
        public long alliId;
        
        @MessageField(name = "def_alli_id",comments = "防守联盟id")
        public long defendAlliId;
        
        @MessageField(name = "node_id",comments = "格子nodeid")
        public int nodeId;
        
        @MessageField(name = "d_gid",comments = "骰子gid")
        public int diceGid;
        
        @MessageField(name = "act_id",client = false)
        public long actId;
    }

    @MessageAction(action = RPCAction.tkRefreshLuckyDice)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "inr", client = false)
        public RPCTKRefreshLuckyDice.Request innerReq;
        
        @MessageField(name = "f", comments = "节点信息")
        public ViewTKWarFormation warFormation;
        
        @MessageField(name = "c_soldiers", comments = "当前士兵")
        public List<Integer> curSoldiers;
        
        @MessageField(name = "bu_gids", comments = "buffgids")
        public List<Integer> buffGids;
        
        @MessageField(name = "score",comments = "得分")
        public int score;
        
    }
}
