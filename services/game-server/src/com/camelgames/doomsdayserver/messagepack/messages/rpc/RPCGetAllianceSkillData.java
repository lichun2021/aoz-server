package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceSkill;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetAllianceSkillData {

    @MessageAction(action = RPCAction.getAllianceSkillData)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceSkillData)
    public static class Response extends ResponseMessage {
        @MessageField(name = "skills")
        public List<ViewAllianceSkill> skillData = Lists.newArrayList();     
        @MessageField(name = "r_skill")
        public Integer recommendSkill;
        @MessageField(name = "ld")
        public int leftDonate;//剩余捐献
    }

}
