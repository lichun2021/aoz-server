package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryWorldMission;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

@RPCAnnotation
public class WorldMissionHandler {
    @RPCMethodAnnotation(auth = true)
    public RPCQueryWorldMission.Response queryWorldMission(RequestContext context, RPCQueryWorldMission.Request request) {
        UserInfo user = context.getUser();
        RPCQueryWorldMission.Response response = new RPCQueryWorldMission.Response();
        WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        response.missions = WorldStageService.instance.getWorldMissionView(worldUser, worldStage);
        return response;
    }

}
