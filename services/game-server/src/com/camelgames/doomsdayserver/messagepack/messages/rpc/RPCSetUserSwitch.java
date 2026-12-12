package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSetUserSwitch {

    @MessageAction(action = RPCAction.setUserSwitch)
    public static class Request extends RequestMessage {
        @MessageField(name = "switches")
        public List<Integer> switches = Lists.newArrayList();
    }

}
