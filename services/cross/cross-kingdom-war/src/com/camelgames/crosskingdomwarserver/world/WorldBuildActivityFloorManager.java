package com.camelgames.crosskingdomwarserver.world;

import com.camelgames.crosskingdomwarserver.buildActivity.service.BuildActivityService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActBuilding;

import java.util.concurrent.ConcurrentHashMap;

public class WorldBuildActivityFloorManager extends WorldEntityProcessor<WorldBuildActivityFloor>{

    public static WorldBuildActivityFloorManager instance = null;

    private ConcurrentHashMap<Long, WorldBuildActivityFloor> floors = new ConcurrentHashMap<>();

    public WorldBuildActivityFloorManager() {
        instance = this;
    }

    public WorldBuildActivityFloor loadFloor(long id) {
        WorldBuildActivityFloor wf = null;
        try {
            long activityId = id / 1000;
            int groupId = (int) id % 1000;
            BuildActBuilding building = BuildActivityService.instance.getBuilding(activityId, groupId);
            if (building != null) {
                wf = new WorldBuildActivityFloor(id);
                wf.create();
                fillData(wf);
            }
        } catch (Exception e) {
            LoggerService.debug("load lottery " + id + " error", e);
        }
        return wf;
    }

    public void fillData(WorldBuildActivityFloor wf) {
        long activityId = wf.getActId();
        int groupId = wf.getGroupId();
        BuildActBuilding building = BuildActivityService.instance.getBuilding(activityId, groupId);
        wf.setFloor(building.getFloor());
    }

    @Override
    protected WorldBuildActivityFloor get(long id) {
        WorldBuildActivityFloor wf = this.floors.get(id);
        if (wf == null) {
            wf = loadFloor(id);
        }
        return wf;
    }

    @Override
    protected void add(WorldBuildActivityFloor floor) {
        floors.put(floor.getId(), floor);
    }

    @Override
    protected void update(WorldBuildActivityFloor floor) {
        floor.getSource().copyFrom(floor);
    }

    @Override
    protected void delete(WorldBuildActivityFloor floor) {
        floors.remove(floor.getId());
    }

    public WorldBuildActivityFloor getFloor(long id, boolean readOnly) {
        WorldBuildActivityFloor floor = WorldEntityManager.instance.getEntity(WorldBuildActivityFloor.class, id);
        if (floor == null) {
            return null;
        }
        return floor.begin(readOnly);
    }

    public WorldBuildActivityFloor getFloorWrite(long id) {
        return getFloor(id, false);
    }

    public WorldBuildActivityFloor getFloorRead(long id) {
        return getFloor(id, true);
    }

    public void refreshFloor(long actId, int groupId) {
        long id = WorldBuildActivityFloor.toId(actId, groupId);
        WorldBuildActivityFloor floor = this.getFloorWrite(id);
        if (floor == null) {
            BuildActBuilding building = BuildActivityService.instance.getBuilding(actId, groupId);
            if (building == null) {
                building = BuildActivityService.instance.createBuilding(actId, groupId);
                floor = new WorldBuildActivityFloor(id);
                floor.create();
            }
        }
    }
}
