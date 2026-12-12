package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCArmamentSkillUpgrade {

    @MessageAction(action = RPCAction.armamentSkillUpgrade)
    public static class Request extends RequestMessage {
    	@MessageField(name = "gid")
    	public int gid;
    }

    @MessageAction(action = RPCAction.armamentSkillUpgrade)
    public static class Response extends ResponseMessage {

    }

}
