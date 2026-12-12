package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCShareHeroSkin {

    @MessageAction(action = RPCAction.shareHeroSkin)
    public static class Request extends RequestMessage {

        @MessageField(name = "world", comments = "是否分享到世界话题，true=是，false=否，仅分享到联盟")
        public Boolean world;

        @MessageField(name = "h_s_gid")
        public Integer heroSkinGid;
    }

    @MessageAction(action = RPCAction.shareHeroSkin)
    public static class Response extends ResponseMessage {
    }
}
