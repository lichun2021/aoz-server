package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCStarUpHeroSkin {

    @MessageAction(action = RPCAction.starUpHeroSkin)
    public static class Request extends RequestMessage {
        @MessageField(name = "h_s_gid")
        public int heroSkinGid;
    }

    @MessageAction(action = RPCAction.starUpHeroSkin)
    public static class Response extends ResponseMessage {

    }
}
