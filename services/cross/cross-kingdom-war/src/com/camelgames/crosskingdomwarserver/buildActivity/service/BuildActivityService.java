package com.camelgames.crosskingdomwarserver.buildActivity.service;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.crosskingdomwarserver.world.WorldBuildActivityFloorManager;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActBuilding;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActBuildingLog;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActServer;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActUserInfo;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActUserScore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.buildActivity.RPCBuildActivityUpdateUserInfo;
import com.camelgames.tools.Time;

import java.util.List;

public class BuildActivityService {
    public static BuildActivityService instance;
    protected GameStorageManager storageManager;

    public BuildActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createAct(BuildActivityConf conf, List<Integer> serverIds) {
        BuildAct act = findBuildAct(conf.getBase().getId());
        if (act == null) {
            act = new BuildAct();
            act.setActId(conf.getBase().getId());
            act.setStartTime(conf.getBase().getBeginTime() * Time.Second);
            act.setEndTime(conf.getBase().getEndTime() * Time.Second);
            storageManager.create(act);
        }
        for (int serverId : serverIds) {
            BuildActServer svr = this.findBuildActServer(conf.getBase().getId(), serverId);
            if (svr == null) {
                svr = new BuildActServer();
                svr.setActivityId(conf.getBase().getId());
                svr.setServerId(serverId);
                this.storageManager.create(svr);
            }
        }

        for (int groupId : conf.getGroupMap().keySet()) {
            WorldBuildActivityFloorManager.instance.refreshFloor(act.getActId(), groupId);
        }
    }

    public BuildAct findBuildAct(long actId) {
        return storageManager.get(BuildAct.class, actId);
    }

    public BuildActServer findBuildActServer(long activityId, int serverId) {
        List<BuildActServer> list = this.storageManager.query(BuildActServer.class, activityId);
        for (BuildActServer l : list) {
            if (l.getServerId() == serverId) {
                return l;
            }
        }
        return null;
    }

    public BuildActUserInfo findUser(long userId) {
        return this.storageManager.get(BuildActUserInfo.class, userId);
    }

    public void tryUpdate(RPCBuildActivityUpdateUserInfo.Request request) {
        BuildActUserInfo user = findUser(request.userId);
        if (user == null) {
            user = new BuildActUserInfo();
            user.fill(request);
            this.storageManager.create(user);
        } else {
            user.fill(request);
            this.storageManager.update(user);
        }
    }

    public BuildActBuilding getBuilding(long actId, int groupId) {
        List<BuildActBuilding> buildings = this.storageManager.query(BuildActBuilding.class, actId);
        for (BuildActBuilding b : buildings) {
            if (b.getGroupId() == groupId) {
                return b;
            }
        }
        return null;
    }

    public BuildActBuilding createBuilding(long actId, int groupId) {
        BuildActBuilding building = new BuildActBuilding();
        building.setActId(actId);
        building.setGroupId(groupId);
        building.setFloor(0);
        this.create(building);
        return building;
    }

    public void create(BuildActBuilding building) {
        this.storageManager.create(building);
    }

    public void update(BuildActBuilding building) {
        this.storageManager.update(building);
    }

    public BuildActUserScore getUserScore(long actId, long userId) {
        List<BuildActUserScore> list = this.storageManager.query(BuildActUserScore.class, userId);
        for (BuildActUserScore score : list) {
            if (score.getActId() == actId) {
                return score;
            }
        }
        return null;
    }

    public void create(BuildActUserScore score) {
        this.storageManager.create(score);
    }

    public void update(BuildActUserScore score) {
        this.storageManager.update(score);
    }

    public void create(BuildActBuildingLog log) {
        this.storageManager.create(log);
    }

    public void update(BuildActBuildingLog log) {
        this.storageManager.update(log);
    }

}
