package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPackageGift;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryPackageGift {

    @MessageAction(action = RPCAction.queryPackageGift)
    public static class Request extends RequestMessage {
        @MessageField(name = "type")
        public int type;// 0是未领取的 1是领取过的
    }

    @MessageAction(action = RPCAction.queryPackageGift)
    public static class Response extends ResponseMessage {
        @MessageField(name = "gifts")
        public List<ViewPackageGift> gifts = Lists.newArrayList();
    }

}
