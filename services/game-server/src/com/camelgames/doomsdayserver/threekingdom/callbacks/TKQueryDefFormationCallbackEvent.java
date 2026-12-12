package com.camelgames.doomsdayserver.threekingdom.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKQueryDefFormation;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKPrepareNode;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

import java.util.List;

public class TKQueryDefFormationCallbackEvent extends TKCallbackEvent {

public static Class<RPCTKQueryDefFormation.Response> clazz = RPCTKQueryDefFormation.Response.class;
    
    private RPCTKQueryDefFormation.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKQueryDefFormation.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKQueryDefFormation-res:" + response);
        List<ViewTKPrepareNode> nodes = response.nodes;
        for (ViewTKPrepareNode node : nodes) {
            if (node.itemUserId != null) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(node.itemUserId);
                if (wu != null) {
                    node.name = wu.getName();
                    node.icon = wu.getSystemIcon();
                    node.customIcon = wu.getCustomIcon();
                }
            }
        }
        this.commitToSend(this.response);
        
    }

}
