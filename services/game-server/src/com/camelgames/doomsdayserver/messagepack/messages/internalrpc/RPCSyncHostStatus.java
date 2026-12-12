package com.camelgames.doomsdayserver.messagepack.messages.internalrpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewBundleConfig;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.messages.view.ViewWhiteList;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSyncHostStatus {
    @MessageAction(action = RPCAction.syncHostStatus, internal = true)
    public static class Request extends RequestMessage {
        @MessageField(name = "servers")
        public List<ViewServerInfo> servers;

        @MessageField(name = "bu")
        public List<ViewBundleConfig> bundles=Lists.newArrayList();
        
        @MessageField(name = "wl")
        public List<ViewWhiteList> whiteList=Lists.newArrayList();
        @MessageField(name = "err_t")
        public int errorTime = 0;
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.syncHostStatus, internal = true)
    public static class Response extends ResponseMessage {
        @MessageField(name = "success")
        public boolean statusOK;
    }

}
