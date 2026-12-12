package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserGmMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCUpdateUserGmMsg {
    @MessageAction(action = RPCAction.updateUserGmMsg)
    public static class Request extends RequestMessage {
    	@MessageField(name = "ids")
    	public List<Long> ids;
    }

    @MessageAction(action = RPCAction.updateUserGmMsg)
    public static class Response extends ResponseMessage {
    	@MessageField(name = "msgs")
    	public List<ViewUserGmMessage> messages = Lists.newArrayList();
    }
}
