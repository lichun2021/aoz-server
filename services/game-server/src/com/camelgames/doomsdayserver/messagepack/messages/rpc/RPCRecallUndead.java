package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRecallUndead {
    @MessageAction(action = RPCAction.recallUndead)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "recallList", required = true)
        public List<Integer> recallList;
      }

}
