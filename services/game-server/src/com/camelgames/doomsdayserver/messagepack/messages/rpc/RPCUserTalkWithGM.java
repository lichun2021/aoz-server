package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserGmMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCUserTalkWithGM {
    @MessageAction(action = RPCAction.userTalkWithGM)
    public static class Request extends RequestMessage {
    	@MessageField(name = "msg")
    	public String message;
    }

    @MessageAction(action = RPCAction.userTalkWithGM)
    public static class Response extends ResponseMessage {
    	@MessageField(name = "s_c")
    	public Integer status;//对话状态
    	@MessageField(name = "msgs")
    	public List<ViewUserGmMessage> messages = Lists.newArrayList();
    	@MessageField(name = "a_u_t")
    	public Integer allowUserTalk;
    }
}
