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

public class RPCSSOCheckServer {
    @MessageAction(action = RPCAction.ssoCheckServer)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "server_id")
        public int serverId;
        @MessageField(name = "url")
        public String url;

    }

    @MessageAction(action = RPCAction.ssoCheckServer)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "ok")
        public boolean ok;
        @MessageField(name = "servers")
        public List<ViewServerInfo> servers;
        @MessageField(name = "bu")
        public List<ViewBundleConfig> bundles = Lists.newArrayList();
        @MessageField(name = "wl")
        public List<ViewWhiteList> whiteList = Lists.newArrayList();
        @MessageField(name = "shield_t")
        public int shieldTime;
        @MessageField(name = "shield_lut")
        public int shieldTimeLastUpdateTime;
        @MessageField(name="b_servers")
        public List<ViewCrossServerConfig> battleServers = Lists.newArrayList();
    }
}
