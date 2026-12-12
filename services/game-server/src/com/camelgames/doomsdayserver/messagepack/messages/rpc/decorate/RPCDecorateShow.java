package com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCDecorateShow {
    
    @MessageAction(action = RPCAction.decorateShow)
    public static class Request extends RequestMessage {
        @MessageField(name = "show_user_id")
        public Integer showUserId;
    }

    @MessageAction(action = RPCAction.decorateShow)
    public static class Response extends ResponseMessage {
        @MessageField(name = "b")
        public List<ViewDecorateBuilding> buildings = Lists.newArrayList();
        
        @MessageField(name = "u")
        public ViewUserSimple user;
        
        @MessageField(name = "d")
        public List<ViewDecorateBuilding> docks = Lists.newArrayList();

        @MessageField(name = "s_a")
        public Integer silverAchieve;
        @MessageField(name = "g_a")
        public Integer goldAchieve;
    }
}
