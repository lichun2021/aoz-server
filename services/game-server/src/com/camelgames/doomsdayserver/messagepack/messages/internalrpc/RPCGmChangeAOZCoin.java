package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGmChangeAOZCoin {
    
    @MessageAction(action = RPCAction.gmChangeAOZCoin, internal = true)
    public static class Request extends RequestMessage {

        @MessageField(name = "change_user_id")
        public long userId;

        @MessageField(name = "gm_aoz_coin")
        public int gmAOZCoin;

        @MessageField(name = "free_aoz_coin", comments = "免费代币")
        public int freeAOZCoin;

        @MessageField(name = "aoz_coin", comments = "付费代币")
        public int aozCoin;


    }
}
