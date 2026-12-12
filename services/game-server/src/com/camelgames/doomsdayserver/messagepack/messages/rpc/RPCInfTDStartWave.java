package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInfTDGame;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCInfTDStartWave {

    @MessageAction(action = RPCAction.infTDStartWave)
    public static class Request extends RequestMessage {
        @MessageField(name = "c")
        public Boolean continueGame;
        
        @MessageField(name = "b_s_items")
        public List<Integer> bornItemData = Lists.newArrayList();
    }

    @MessageAction(action = RPCAction.infTDStartWave)
    public static class Response extends ResponseMessage {
        @MessageField(name = "key")
        public String key; //用来做数据校验的key

        @MessageField(name = "data")
        public ViewInfTDGame gameData;
    }

}
