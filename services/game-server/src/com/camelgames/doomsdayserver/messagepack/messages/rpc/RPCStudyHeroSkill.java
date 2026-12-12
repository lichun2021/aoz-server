package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCStudyHeroSkill {
    @MessageAction(action = RPCAction.studyHeroSkill)
    public static class Request extends RequestMessage {
        @MessageField(name = "s")
        public int skillGid;
        
        @MessageField(name = "h_gid")
        public int heroGid;
        
        @MessageField(name = "s_p")
        public int skillPos;//0 1 2
    }
}
