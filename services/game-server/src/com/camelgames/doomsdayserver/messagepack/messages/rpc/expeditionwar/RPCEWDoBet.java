package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;

public class RPCEWDoBet {

    @MessageAction(action = RPCAction.ewDoBet, comments = "新远征下注")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "ewid", client = false, comments = "废弃")
        public Long expeditionWarId;

        @MessageField(name = "wid", comments = "新远征warId")
        public long warId;

        @MessageField(name = "b_s", comments = "下注的server")
        public int betServer;

        @MessageField(name = "b_m", comments = "下注钻石")
        public int betMojo;

        @MessageField(name = "m_e", client = false, comments = "钻石否使足够,战斗服校验")
        public Boolean mojoEnough;

        @MessageField(name = "c_l", client = false, comments = "主城等级,战斗服校验")
        public int cityLevel;
    }

    @MessageAction(action = RPCAction.ewDoBet)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "innr", client = false)
        public RPCEWDoBet.Request innerReq;

        @MessageField(name = "v1", client = false)
        public Long seasonIdx;

        @MessageField(name = "v2", client = false)
        public Long loopIdx;

        @MessageField(name = "v3", client = false)
        public String betStr;

        @MessageField(name = "v4", client = false)
        public Integer orderId;
    }

}
