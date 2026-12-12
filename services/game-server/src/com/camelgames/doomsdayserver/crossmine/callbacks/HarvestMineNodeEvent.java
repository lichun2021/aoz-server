package com.camelgames.doomsdayserver.crossmine.callbacks;

import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCHarvestMineNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;

public class HarvestMineNodeEvent extends CrossMineCallbackEvent {

    public static Class<RPCHarvestMineNode.Response> clazz = RPCHarvestMineNode.Response.class;

    private RPCHarvestMineNode.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCHarvestMineNode.Response) message;
    }

    @Override
    public void exec() {
        if (this.response.harvestResult == 1) {
            MapNodeManager.getInstance().lockUser(response.userId);
            CrossMineLocalService.instance.processHarvestMineNodeResponse(this.response.userId, this.response.node.id, this.response.node.level,
                    this.response.harvestResource, this.response.farmTime, this.response.needRefreshMineNode, response);
            if (this.response.needNotifyClient) {
                this.commitToSend(this.response);
            }
        }
    }
}
