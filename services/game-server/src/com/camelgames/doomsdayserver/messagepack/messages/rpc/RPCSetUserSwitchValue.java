package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCSetUserSwitchValue {

    @MessageAction(action = RPCAction.setUserSwitchValue)
    public static class Request extends RequestMessage {
        @MessageField(name = "switches", comments = "格式: gid,open,value")
        public List<Integer> switches = Lists.newArrayList();
    }

}
