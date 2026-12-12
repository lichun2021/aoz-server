package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossKingdomWarDeclare {

    @MessageAction(action = RPCAction.crossKingdomWarDeclare)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "e_sid")
        public Integer enemyServerId;
        @MessageField(name = "d_t")
        public Integer declareTime;
    }

    @MessageAction(action = RPCAction.crossKingdomWarDeclare)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "p1", client = false)
        public Long warId;
        @MessageField(name = "p2", client = false)
        public Integer attackServerId;
        @MessageField(name = "p3", client = false)
        public Integer defendServerId;
        @MessageField(name = "p4", client = false)
        public Long startTime;
        @MessageField(name = "p5", client = false)
        public Long finishTime;
        @MessageField(name = "p6", client = false)
        public Long weekStart;
        @MessageField(name = "p7", client = false)
        public Long loopStart;
        @MessageField(name = "p8", client = false)
        public Long openUser;
        @MessageField(name = "p9", client = false)
        public Long createTime;
        @MessageField(name = "p11", client = false)
        public List<Long> attackAlliance;
        @MessageField(name = "p12", client = false)
        public List<Long> defendAlliance;
        @MessageField(name = "p13", client = false)
        public Long attackWinAllianceId;
        @MessageField(name = "p14", client = false)
        public Long defendWinAllianceId;
        @MessageField(name = "p15", client = false)
        public Integer status;
        @MessageField(name = "p16", client = false)
        public Integer attackOldXp;
        @MessageField(name = "p17", client = false)
        public Integer attackNewXp;
        @MessageField(name = "p18", client = false)
        public Integer defendOldXp;
        @MessageField(name = "p19", client = false)
        public Integer defendNewXp;
        @MessageField(name = "p20", client = false)
        public Map<Long, Integer> scores;
        @MessageField(name = "p21", client = false)
        public Long attackKingId;
        @MessageField(name = "p22", client = false)
        public Long defendKingId;
        @MessageField(name = "p23", client = false)
        public Boolean declareMail;
        @MessageField(name = "p24", client = false)
        public Boolean remindMail;
        @MessageField(name = "p25", client = false)
        public Boolean rewardMail;
        @MessageField(name = "p26", client = false)
        public Boolean occupyMail;
        @MessageField(name = "p27", client = false)
        public Integer result;
    }

}
