package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarDonateItem;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarDonateTask;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCValleyWarQueryDonate {
    @MessageAction(action = RPCAction.valleyWarQueryDonate)
    public static class Request extends RequestMessage {
        
    }

    @MessageAction(action = RPCAction.valleyWarQueryDonate)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "items", comments = "捐献道具")
        public List<ViewValleyWarDonateItem> items = Lists.newArrayList();

        @MessageField(name = "tp", comments = "贡献")
        public Integer totalPoint;

        @MessageField(name = "t")
        public List<ViewValleyWarDonateTask> tasks = Lists.newArrayList();
    }
}
