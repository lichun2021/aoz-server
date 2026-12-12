package com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDecorateDockUpgrade {
    @MessageAction(action = RPCAction.decorateDockUpgrade)
    public static class Request extends RequestMessage {
        @MessageField(name = "g")
        public int gid;
    }

    @MessageAction(action = RPCAction.decorateDockUpgrade)
    public static class Response extends ResponseMessage {
        @MessageField(name = "d")
        public ViewDecorateBuilding building;
        
        @MessageField(name = "u_d")
        public ViewDecorateBuilding unlockBuilding;

        @MessageField(name = "s_a")
        public Integer silverAchieve;
        @MessageField(name = "g_a")
        public Integer goldAchieve;
    }
}
