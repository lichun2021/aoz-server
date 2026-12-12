package com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCSWSyncCommand {
    @MessageAction(action = RPCAction.swSyncCommand)
    public static class Response extends ResponseMessage {
    	 @MessageField(name = "m")
         public String message;
         @MessageField(name = "c")
         public Integer commandType;
    }
}
