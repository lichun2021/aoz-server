package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.BuildingOperationType;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCBuildingOperation {

    @MessageAction(action = RPCAction.buildingOperation)
    public static class Request extends RequestMessage {
        @MessageField(name = "gid")
        public int gid;
        @MessageField(name = "type")
        public BuildingOperationType type;
        @MessageField(name = "id")
        public long id;
        @MessageField(name = "position")
        public int position;
        @MessageField(name = "directComplete")
        public boolean directComplete = false;
        
        @MessageField(name = "useMojo")
        public boolean useMojo = false;

        @MessageField(name = "u_c")
        public Long upgradeCode;
        
        @MessageField(name = "sui")
        public List<Integer> speedUpItems; // gid,level,count
        
        @MessageField(name = "r_i", comments = "一键使用的资源道具")
        public List<Integer> resItems = Lists.newArrayList(); // gid,level,count
    }

}