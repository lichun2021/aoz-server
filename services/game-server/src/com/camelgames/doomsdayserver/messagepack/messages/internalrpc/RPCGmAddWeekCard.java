package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGmAddWeekCard {

    @MessageAction(action = RPCAction.gmAddWeekCard, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "ul")
        public List<Long> users = Lists.newArrayList();
        @MessageField(name = "wt")
        public Integer weekCardType; // 周卡类型 25:粮食 26:木材 27:石料 28:铁矿 29:加速
    }

}
