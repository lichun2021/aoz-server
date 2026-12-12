package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceSkill;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceSkillDonate {

    @MessageAction(action = RPCAction.allianceSkillDonate)
    public static class Request extends RequestMessage {
       @MessageField(name = "gid")
        public int gid;//技能gid
       @MessageField(name = "c")
       public int count;
    }

    @MessageAction(action = RPCAction.allianceSkillDonate)
    public static class Response extends ResponseMessage {
        @MessageField(name = "skill")
        public ViewAllianceSkill skill;      
    }
}
