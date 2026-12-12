package com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary;

import com.camelgames.doomsdayserver.messagepack.messages.ForwardableRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerTicker;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGsGiveFlowerMessage {

    @MessageAction(action = RPCAction.gsGiveFlowerMessage, internal = true)
    public static class Request extends ForwardableRequestMessage {
        @MessageField(name = "s_v_t")
        public ViewGiveFlowerTicker showViewTicker; // 新特效

        @MessageField(name = "s_t")
        public ViewTicker showTicker; // 老跑马

        @MessageField(name = "g_s_id")
        public Integer giveServerId;

        @MessageField(name = "g_uid")
        public Long giveUserId;
    }


    @MessageAction(action = RPCAction.gsGiveFlowerMessage, internal = true)
    public static class Response extends ResponseMessage {

    }
}
