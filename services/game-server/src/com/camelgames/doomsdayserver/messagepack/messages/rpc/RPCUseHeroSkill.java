package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUseHeroSkill {

    @MessageAction(action = RPCAction.useHeroSkill)
    public static class Request extends RequestMessage {
        @MessageField(name = "h_gid")
        public Integer heroGid;
        
        @MessageField(name = "tar_uid")
        public Long targetUserId;
    }

    @MessageAction(action = RPCAction.useHeroSkill)
    public static class Response extends ResponseMessage {
        /**
         * 仅仅是用于客户端显示的字段,不用做其他逻辑
         */
        @MessageField(name = "e")
        public Object extData;
    }

}
