package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCheckGmSessionStatus {
    @MessageAction(action = RPCAction.checkGmSessionStatus)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.checkGmSessionStatus)
    public static class Response extends ResponseMessage {
    	@MessageField(name = "s_c")
    	public Integer status;//1是开启 0是关闭
    	
    	@MessageField(name = "a_u_t")
    	public int allowUserTalk;
    }
}
