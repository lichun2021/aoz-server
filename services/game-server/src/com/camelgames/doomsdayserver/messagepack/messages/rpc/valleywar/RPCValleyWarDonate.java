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

public class RPCValleyWarDonate {
    @MessageAction(action = RPCAction.valleyWarDonate)
    public static class Request extends RequestMessage {
        @MessageField(name = "g")
        public Integer gid;
        
        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.valleyWarDonate)
    public static class Response extends ResponseMessage {
        
        @MessageField(name = "items", comments = "捐献道具")
        public List<ViewValleyWarDonateItem> items = Lists.newArrayList();

        @MessageField(name = "tp", comments = "贡献")
        public Integer totalPoint;

        @MessageField(name = "t")
        public List<ViewValleyWarDonateTask> tasks = Lists.newArrayList();
        
        @MessageField(name = "p")
        public Integer point;

        @MessageField(name = "d_r_c")
        public Integer donateRewardCount;
        
        @MessageField(name = "r_c")
        public Integer realCount;
    }
}
