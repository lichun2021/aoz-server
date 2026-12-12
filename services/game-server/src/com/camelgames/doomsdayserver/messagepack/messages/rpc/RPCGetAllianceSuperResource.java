package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewResourceNodeSimple;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceSuperResource {

    @MessageAction(action = RPCAction.getAllianceSuperResource)
    public static class Request extends RequestMessage {
        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.getAllianceSuperResource)
    public static class Response extends ResponseMessage {
        @MessageField(name = "buildings")
        public List<ViewAllianceBuilding> buildings = new ArrayList<ViewAllianceBuilding>();
        
        @MessageField(name = "total")
        public Integer superResourceTotalNum;
        @MessageField(name = "recover_n")
        public Integer superResourceRecoverNum;
        @MessageField(name = "full_n")
        public Integer superResourceFullNum;
        @MessageField(name = "farm_n")
        public Integer superResourceCanFarmNum;
        @MessageField(name = "super_n")
        public List<ViewResourceNodeSimple> superResourceList;

        @MessageField(name = "super_n_r")
        public List<ViewResourceNodeSimple> recoverSuperResourceList;
    }
}
