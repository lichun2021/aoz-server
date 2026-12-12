package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.service.activity.common.ConsumeActivityManager.ViewConsumeActivityChest;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetConsumeActivityData {

    @MessageAction(action = RPCAction.getConsumeActivityData)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getConsumeActivityData)
    public static class Response extends ResponseMessage {

        @MessageField(name = "aid")
        public long activityId;
        @MessageField(name = "cic")
        public int consumedItemCount;
        @MessageField(name = "ci")
        public Reward consumeItem;
        @MessageField(name = "mpr")
        public int mojoPrice;
        @MessageField(name = "pic")
        public String pic;
        @MessageField(name = "eff")
        public String effect;
        @MessageField(name = "str")
        public int stringId;
        @MessageField(name = "che")
        public List<ViewConsumeActivityChest> chests = new ArrayList<ViewConsumeActivityChest>();
    }

}
