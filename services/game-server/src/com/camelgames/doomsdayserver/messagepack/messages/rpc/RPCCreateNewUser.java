package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCreateNewUser {

    @MessageAction(action = RPCAction.createNewUser)
    public static class Request extends RequestMessage {
        @MessageField(name = "choose_svr", comments = "玩家选择的serverId")
        public Integer chooseServerId;
        
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.createNewUser)
    public static class Response extends ResponseMessage {
        @MessageField(name = "au_k")
        public String authKey;
        @MessageField(name = "uid")
        public long userId;
    }

}
