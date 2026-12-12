package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewIconBox;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetIconBox {

    @MessageAction(action = RPCAction.getIconBox)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.getIconBox)
    public static class Response extends ResponseMessage {
        @MessageField(name = "icons_b")
        public List<ViewIconBox> iconBoxs = Lists.newArrayList();
    }

}
