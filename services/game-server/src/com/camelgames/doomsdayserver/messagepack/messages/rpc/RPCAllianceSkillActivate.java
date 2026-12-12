package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceSkill;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAllianceSkillActivate {
    @MessageAction(action = RPCAction.allianceSkillActivate)
    public static class Request extends RequestMessage {
       @MessageField(name = "gid")
        public int gid;//技能gid       
       @MessageField(name = "mine_t")
       public int superMineType;   
       @MessageField(name = "kuid")
       public Long kickUserId;
      }

    @MessageAction(action = RPCAction.allianceSkillActivate)
    public static class Response extends ResponseMessage {
        @MessageField(name = "skill")
        public ViewAllianceSkill skill;      
    }
}
