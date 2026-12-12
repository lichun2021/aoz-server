package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCEWUsePrepareSkill {

    @MessageAction(action = RPCAction.ewUsePrepareAllianceSkill)
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "s_gid")
        public int skillGid;

        @MessageField(name = "a_id", client = false)
        public long allianceId;

        @MessageField(name = "w_id", client = false)
        public long warId;

        @MessageField(name = "b_t", client = false)
        public Integer buffType;

        @MessageField(name = "p_l", client = false)
        public Integer prepareLevel;

        @MessageField(name = "p_b", client = false)
        public List<Integer> prepareBuff;

        @MessageField(name = "e_t", client = false)
        public Long expireTime;

        @MessageField(name = "u_ids", client = false)
        public List<Long> userIds;
    }

    @MessageAction(action = RPCAction.ewUsePrepareAllianceSkill)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inr", client = false)
        public RPCEWUsePrepareSkill.Request innerReq;
    }
}
