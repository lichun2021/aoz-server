package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewInspireEffect;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCRWQueryInspire {
    @MessageAction(action = RPCAction.rwQueryInspire)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.rwQueryInspire)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "eff")
        public List<ViewInspireEffect> effect;

        @MessageField(name = "ci")
        public Boolean canInspire;

        @MessageField(name = "c")
        public Integer cost;

    }
}
