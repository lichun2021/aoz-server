package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCActiveVehicleTech {

    @MessageAction(action = RPCAction.activeVehicleTech)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "gid", required = true)
        public Integer gid;
        
        @MessageField(name = "useM",required = true)
        public Boolean useMojo;
        
        @MessageField(name = "r_i", comments = "一键使用的资源道具")
        public List<Integer> resItems = Lists.newArrayList(); // gid,level,count
    }
}
