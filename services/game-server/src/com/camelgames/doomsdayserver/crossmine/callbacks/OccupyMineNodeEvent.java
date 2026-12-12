package com.camelgames.doomsdayserver.crossmine.callbacks;

import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCOccupyMineNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;

public class OccupyMineNodeEvent extends CrossMineCallbackEvent {

    public static Class<RPCOccupyMineNode.Response> clazz = RPCOccupyMineNode.Response.class;

    private RPCOccupyMineNode.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCOccupyMineNode.Response) message;
    }

    @Override
    public void exec() {
        MapNodeManager.getInstance().lockUser(response.userId);
        CrossMineLocalService.instance.processOccupyResponse(this.response);
        if (!response.isDefenderMessage()) {
            this.commitToSend(this.response);
        }
    }
}
