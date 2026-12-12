package com.camelgames.doomsdayserver.threekingdom.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKMovePrepareIsland;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKPrepareNode;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class TKMovePrepareIslandCallbackEvent extends TKCallbackEvent {
    
    public static Class<RPCTKMovePrepareIsland.Response> clazz = RPCTKMovePrepareIsland.Response.class;
    
    private RPCTKMovePrepareIsland.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCTKMovePrepareIsland.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCTKMovePrepareIsland-res:" + response);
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
        if (response.success) {
            RPCTKMovePrepareIsland.Response res = new RPCTKMovePrepareIsland.Response();
            res.nodes = response.nodes;
            res.idles = response.idles;
            Set<Long> member = AllianceService.instance.getAllianceMemberIdList(response.innerReq.alliId);
            res.sid = 0;
            res.success = true;
            member.remove(response.userId);
            res.users = new ArrayList<Long>(member);
            this.commitToSend(res);
        }
    }

}
