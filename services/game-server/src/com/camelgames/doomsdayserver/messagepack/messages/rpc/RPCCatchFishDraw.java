package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCatchFishDraw {

    @MessageAction(action = RPCAction.catchFishDraw)
    public static class Request extends RequestMessage {
        @MessageField(name = "t", comments = "1:抽一次, 10:抽10次")
        public int type;
    }
    
    @MessageAction(action = RPCAction.catchFishDraw)
    public static class Response extends ResponseMessage {
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "e")
        public int exp;
        @MessageField(name = "m_e")
        public int maxExp;
        @MessageField(name = "s")
        public int score;
        @MessageField(name = "f_xy", comments = "鱼群位置")
        public double fishRange;
        @MessageField(name = "n", comments = "保底提示")
        public int num;
        @MessageField(name = "d", comments = "保底提示")
        public String desc;
    }
}
