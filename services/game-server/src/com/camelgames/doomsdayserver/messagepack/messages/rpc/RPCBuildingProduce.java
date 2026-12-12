package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCBuildingProduce {

    @MessageAction(action = RPCAction.buildingProduce)
    public static class Request extends RequestMessage {
        
        @MessageField(name = "id", required = true)
        public Long id;
        
        @MessageField(name = "productionsList", required = true)
        public List<Integer> productionsList;
        
        @MessageField(name = "directComplete")
        public boolean directComplete = false;
        
        @MessageField(name = "useMojo")
        public boolean useMojo = false;
        
        @MessageField(name = "seid")
        public Long syncEquipId; // -1表示不使用老装备来合成新装备
        
        @MessageField(name = "r_i", comments = "一键使用的资源道具")
        public List<Integer> resItems = Lists.newArrayList(); // gid,level,count
    }
}
