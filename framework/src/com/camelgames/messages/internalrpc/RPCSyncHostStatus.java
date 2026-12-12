package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewBundleConfig;
import com.camelgames.messages.view.ViewCrossServerConfig;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.messages.view.ViewWhiteList;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSyncHostStatus {
    @MessageAction(action = RPCAction.syncHostStatus, internal = true)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "server_id")
        public int serverId;
        @MessageField(name = "servers")
        public List<ViewServerInfo> servers;
       //0315后续删除，临时保留
        @MessageField(name = "r_v")
        public int resourceVersion;
        @MessageField(name = "bu")
        public List<ViewBundleConfig> bundles=Lists.newArrayList();
        @MessageField(name = "wl")
        public List<ViewWhiteList> whiteList=Lists.newArrayList();
        @MessageField(name = "err_t")
        public int errorTime = 0;
        
        @MessageField(name="cross_servers")
        public List<ViewCrossServerConfig> crossServers = Lists.newArrayList();
    }    
    @MessageAction(action = RPCAction.syncHostStatus, internal = true)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "success")
        public boolean statusOK;
    }

}
