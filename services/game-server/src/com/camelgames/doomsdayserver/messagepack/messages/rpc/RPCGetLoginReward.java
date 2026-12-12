package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLoginReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetLoginReward {

    @MessageAction(action = RPCAction.getLoginReward)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getLoginReward)
    public static class Response extends ResponseMessage {
        @MessageField(name = "sign_d")
        public Integer signInDays;
        @MessageField(name = "sign_sp")
        public Integer signInShowPanel;
        @MessageField(name = "rewards")
        public List<ViewLoginReward> rewards = Lists.newArrayList();
    }

}
