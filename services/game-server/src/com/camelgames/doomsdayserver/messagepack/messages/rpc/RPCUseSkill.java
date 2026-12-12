package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCUseSkill {

    @MessageAction(action = RPCAction.useSkill , comments = "使用领主技能")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "gid")
        public Integer gid;
        
        @MessageField(name = "lwid", client = false, comments = "蛮荒的warId")
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
        
        @MessageField(name = "rwid", client = false, comments = "吃鸡warId")
        public Long royalWarId;

        @MessageField(name = "swid", client = false, comments = "地格争夺warId")
        public Long survivalWarId;
    }

    @MessageAction(action = RPCAction.useSkill)
    public static class Response extends CrossResponseMessage {
        /**
         * 仅仅是用于客户端显示的字段,不用做其他逻辑
         */
        @MessageField(name = "e")
        public Object extData;
        

        @MessageField(name = "inr", client = false)
        public RPCUseSkill.Request innerReq;
    }

}
