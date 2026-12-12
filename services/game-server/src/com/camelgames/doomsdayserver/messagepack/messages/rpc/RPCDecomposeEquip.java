package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMaterial;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCDecomposeEquip {

    @MessageAction(action = RPCAction.decomposeEquip)
    public static class Request extends RequestMessage {
        @MessageField(name = "id")
        public Long id;
        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.decomposeEquip)
    public static class Response extends ResponseMessage {
        @MessageField(name = "materials")
        public List<ViewMaterial> materials = Lists.newArrayList();
    }

}
