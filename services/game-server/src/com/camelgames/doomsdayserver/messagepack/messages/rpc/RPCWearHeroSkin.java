package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCWearHeroSkin {

    @MessageAction(action = RPCAction.wearHeroSkin)
    public static class Request extends RequestMessage {
        @MessageField(name = "h_s_gid")
        public int heroSkinGid;

        @MessageField(name = "w")
        public int wear; // 1:穿戴 0：不穿戴
    }

    @MessageAction(action = RPCAction.wearHeroSkin)
    public static class Response extends ResponseMessage {
    }
}
