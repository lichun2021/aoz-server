package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCEWUpdateStar {

    @MessageAction(action = RPCAction.ewUpdateStar, comments = "新远征-设置星球名称")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "s_n", comments = "星球名")
        public String starName;

        @MessageField(name = "c_k", client = false, comments = "是否是当前国王,用于校验")
        public Boolean currentKing;

        @MessageField(name = "s_i", comments = "星球ID")
        public Integer starId;
    }

    @MessageAction(action = RPCAction.ewUpdateStar)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "innr", client = false)
        public RPCEWUpdateStar.Request innerReq;
    }

}
