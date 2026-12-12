package com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

import java.util.List;

public class RPCDecorateBuild {
    @MessageAction(action = RPCAction.decorateBuild)
    public static class Request extends RequestMessage {
        @MessageField(name = "g")
        public int gid;
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "x")
        public int x;
        @MessageField(name = "y")
        public int y;
        
        @MessageField(name = "useMojo")
        public Boolean useMojo = false;
        
        @MessageField(name = "r_i", comments = "一键使用的资源道具")
        public List<Integer> resItems = Lists.newArrayList(); // gid,level,count
    }

    @MessageAction(action = RPCAction.decorateBuild)
    public static class Response extends ResponseMessage {
        @MessageField(name = "b")
        public ViewDecorateBuilding building;
        @MessageField(name = "s_a")
        public Integer silverAchieve;
        @MessageField(name = "g_a")
        public Integer goldAchieve;
    }
}
