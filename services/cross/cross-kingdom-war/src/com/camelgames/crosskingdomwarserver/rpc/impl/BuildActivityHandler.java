package com.camelgames.crosskingdomwarserver.rpc.impl;

import com.camelgames.crosskingdomwarserver.buildActivity.BuildActivityManager;
import com.camelgames.crosskingdomwarserver.buildActivity.service.BuildActivityService;
import com.camelgames.crosskingdomwarserver.rpc.RPCAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RPCMethodAnnotation;
import com.camelgames.crosskingdomwarserver.rpc.RequestContext;
import com.camelgames.crosskingdomwarserver.world.WorldBuildActivityFloor;
import com.camelgames.crosskingdomwarserver.world.WorldBuildActivityFloorManager;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActBuilding;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActBuildingLog;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActUserScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityBuild;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityUpdateUserInfo;
import com.camelgames.tools.Time;

@RPCAnnotation
public class BuildActivityHandler {

    @RPCMethodAnnotation(auth = false)
    public void updateCrossUserInfo(RequestContext context, RPCBuildActivityUpdateUserInfo.Request request) {
        BuildActivityService.instance.tryUpdate(request);
    }

    @RPCMethodAnnotation(auth = false)
    public RPCBuildActivityBuild.Response build(RequestContext context, RPCBuildActivityBuild.Request request) {
        RPCBuildActivityBuild.Response response = new RPCBuildActivityBuild.Response();
        long userId = request.userId;
        long actId = request.actId;
        int count = request.count; // 盖楼次数
        int serverId = request.fromServerId;
        BuildActivityConf conf = BuildActivityManager.instance.getConf(actId);
        int groupId = conf.getServerGroupMap().get(serverId);
        WorldBuildActivityFloor floor = WorldBuildActivityFloorManager.instance.getFloorWrite(WorldBuildActivityFloor.toId(actId, groupId));
        BuildActUserScore score = BuildActivityService.instance.getUserScore(actId, userId);
        int addScore = 0;
        if (score == null) {
            score = new BuildActUserScore();
            score.setActId(actId);
            score.setUserId(userId);
            score.setGroupId(groupId);
            score.setRefreshTime(Time.nowLong());
            BuildActivityService.instance.create(score);
        }
        int startFloor = floor.getFloor() + 1;
        int endFloor = floor.getFloor() + count;
        for (int i = 0; i < count; i++) {
            floor.setFloor(floor.getFloor() + 1);
            addScore += floor.getFloor() % 10 == 0 ? 20 : 10;
        }
        floor.update();
        BuildActBuildingLog log = new BuildActBuildingLog();
        log.setActId(actId);
        log.setGroupId(groupId);
        log.setStartFloor(startFloor);
        log.setEndFloor(endFloor);
        log.setUserId(userId);
        BuildActivityService.instance.create(log);

        score.addScore(count);
        score.setRefreshTime(Time.nowLong());
        BuildActivityService.instance.update(score);
        BuildActBuilding building = BuildActivityService.instance.getBuilding(actId, groupId);
        building.setFloor(floor.getFloor());
        BuildActivityService.instance.update(building);

        response.floor = floor.getFloor();
        response.score = addScore;
        response.innerReq = request;
        response.groupId = groupId;

        return response;
    }
}
