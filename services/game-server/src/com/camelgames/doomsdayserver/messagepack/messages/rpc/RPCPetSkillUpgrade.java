package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCPetSkillUpgrade {
    @MessageAction(action = RPCAction.petSkillUpgrade)
    public static class Request extends RequestMessage {
        @MessageField(name = "tid", required = true)
        public long skillId;
        @MessageField(name = "ids")
        public List<Long> ids;
        @MessageField(name = "it_c")
        public List<Integer> xpCardCount;
    }

}
