package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCAllianceInviteList {

    @MessageAction(action = RPCAction.inviteJoinAllianceLists)
    public static class Request extends RequestMessage {
        @MessageField(name = "kw")
        public String keyWords;
        @MessageField(name = "op")
        public Boolean openPanel; // true :第一次打开板子时，服务器把缓存数据清空, false:其他情况
    }

    @MessageAction(action = RPCAction.inviteJoinAllianceLists)
    public static class Response extends ResponseMessage {
        @MessageField(name = "users")
        public List<ViewUserSimple> users = Lists.newArrayList();
    }

}
