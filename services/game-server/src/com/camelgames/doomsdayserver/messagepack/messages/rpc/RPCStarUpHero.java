package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperAttribute;

public class RPCStarUpHero {
    @MessageAction(action = RPCAction.starUpHero)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "h",required = true)
        public int heroGid;
    }
    
    @MessageAction(action = RPCAction.starUpHero)
    public static class Response extends CrossResponseMessage {
        @MessageField(name="a", comments="5星以后升星随机得到的超凡属性")
        public ViewSuperAttribute attribute;
    }
}
