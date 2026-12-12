package com.camelgames.doomsdayserver.world;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.bean.StageInfo;
import com.camelgames.doomsdayserver.bean.WorldMissionInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.WorldStageService;

public class WorldMissionManager extends WorldEntityProcessor<WorldMission> {

    ConcurrentHashMap<Long, ReentrantLock> missionLocks = new ConcurrentHashMap<Long, ReentrantLock>();
    ConcurrentHashMap<Long, WorldMission> missionMap = new ConcurrentHashMap<Long, WorldMission>();

    @Override
    protected WorldMission get(long id) {
        WorldMission mission = missionMap.get(id);
        if (mission == null) {
            synchronized (this) {
                WorldMissionInfo info = WorldStageService.instance.findWorldMission(id);
                if (info != null) {
                    mission = new WorldMission();
                    mission.setId(id);
                    mission.fillData(info);
                    mission.create();
                    LoggerService.debug("load world mission {} from database!", id);
                }
            }
        }
        return mission;
    }

    @Override
    protected void add(WorldMission mission) {
        missionMap.put(mission.getId(), mission);
    }

    @Override
    protected void update(WorldMission mission) {
        mission.getSource().copyFrom(mission);
    }

    @Override
    protected void delete(WorldMission mission) {
        throw new RuntimeException("unsupported!");
    }

    private WorldMission getWorldMission(long id, boolean readOnly) {
        WorldMission mission = WorldEntityManager.instance.getEntity(WorldMission.class, id);
        if (mission == null) {
            return null;
        }
        return mission.begin(readOnly);
    }

    public WorldMission getWorldMissionRead(long id) {
        return getWorldMission(id, true);
    }

    public WorldMission getWorldMissionWrite(long id) {
        return getWorldMission(id, false);
    }

    public static WorldMissionManager getInstance() {
        return WorldEntityManager.instance.getProcessor(WorldMission.class);
    }

    public void fillData(WorldStage worldStage, StageInfo stage) {
        worldStage.setStageId(stage.getId());
        worldStage.setStageLevel(stage.getStageLevel());
        worldStage.setStartTime(stage.getStartTime());
        worldStage.setBeginFinishTime(stage.getBeginFinishTime());
        worldStage.setForceFinishTime(stage.getForceFinishTime());
    }

    ReentrantLock getWorldMissionLock(long id) {
        WorldMission mission = WorldEntityManager.instance.getEntity(WorldMission.class, id);
        if (mission != null) {
            return this.missionLocks.computeIfAbsent(id, key -> new ReentrantLock(true));
        }
        return null;
    }
}
