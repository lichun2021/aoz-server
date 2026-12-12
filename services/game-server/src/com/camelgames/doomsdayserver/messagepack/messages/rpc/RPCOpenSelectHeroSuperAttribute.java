package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperAttribute;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCOpenSelectHeroSuperAttribute {
    @MessageAction(action = RPCAction.openSelectHeroSuperAttribute)
    public static class Request extends RequestMessage {
        @MessageField(name = "h_gid", comments="英雄的gid")
        public Integer heroGid;
        @MessageField(name = "attri_id", comments = "需要替换的属性id")
        public Integer attriId;
    }

    @MessageAction(action = RPCAction.openSelectHeroSuperAttribute)
    public static class Response extends ResponseMessage {
        @MessageField(name = "attri_list", comments = "备选列表")
        public List<ViewSuperAttribute> viewSuperAttributeList;
    }
}
