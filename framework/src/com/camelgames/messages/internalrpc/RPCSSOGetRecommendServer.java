package com.camelgames.messages.internalrpc;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCSSOGetRecommendServer {
    @MessageAction(action = RPCAction.ssoGetRecommendServer, comments = "游戏服连单点查询推荐服务器列表")
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid", comments = "查询的用户ID")
        public long userId;
    }

    @MessageAction(action = RPCAction.ssoGetRecommendServer)
    public static class Response extends BaseResponseMessage {

        @MessageField(name = "list")
        public List<ViewServerInfo> list = Lists.newArrayList();

    }
}
