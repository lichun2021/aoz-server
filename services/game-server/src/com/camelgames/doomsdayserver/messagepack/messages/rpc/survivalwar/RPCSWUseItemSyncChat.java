package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWUseItemSyncChat {
    @MessageAction(action = RPCAction.swUseItemSyncChat, internal = true)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "s1", client = false)
        public String fromUserName;
        @MessageField(name = "s2", client = false)
        public String fromAllianceShortName;
        @MessageField(name = "s3", client = false)
        public String warId;
        @MessageField(name = "s4", client = false)
        public String nodeId;
        @MessageField(name = "score",client = false)
        public String score;
        @MessageField(name = "s5", client = false)
        public Long allianceId;
        @MessageField(name = "s6", client = false,comments = "随便取联盟内一名玩家id")
        public Long userId;
    }
}
