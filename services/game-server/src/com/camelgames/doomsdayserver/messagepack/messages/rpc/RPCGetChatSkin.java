package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewChatSkin;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetChatSkin {

    @MessageAction(action = RPCAction.getChatSkin)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.getChatSkin)
    public static class Response extends ResponseMessage {
        @MessageField(name = "v_c_b_list")
        public List<ViewChatSkin> viewChatSkinList = Lists.newArrayList();
    }

}
