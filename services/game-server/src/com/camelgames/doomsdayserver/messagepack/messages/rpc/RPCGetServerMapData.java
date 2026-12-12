package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewServerMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStarMapData;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetServerMapData {

    @MessageAction(action = RPCAction.getServerMapData)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.getServerMapData)
    public static class Response extends ResponseMessage {
        @MessageField(name = "s_d")
        public List<ViewServerMapData> server = Lists.newArrayList();
        
        @MessageField(name = "star")
        public List<ViewStarMapData> star = Lists.newArrayList();
    }

}
