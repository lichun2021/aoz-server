package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCGetViceCityPackageHistory {

    @MessageAction(action = RPCAction.getViceCityPackageHistory)
    public static class Request extends RequestMessage {
        @MessageField(name = "c_gid")
        public int cityGid;
    }

    @MessageAction(action = RPCAction.getViceCityPackageHistory)
    public static class Response extends ResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> users = Lists.newArrayList();
    }

}
