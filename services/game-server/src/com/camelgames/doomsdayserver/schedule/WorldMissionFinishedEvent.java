package com.camelgames.doomsdayserver.schedule;

import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.bean.WorldMissionInfo;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.WorldStageService;

public class WorldMissionFinishedEvent extends ScheduleEvent {

    private int gid;
    private float rewardRatio;

    private static ReentrantLock lock = new ReentrantLock();

    public WorldMissionFinishedEvent(long id, float rewardRatio, long delay) {
        super(delay);
        this.gid = (int) id;
        this.rewardRatio = rewardRatio;
    }

    public WorldMissionFinishedEvent(long id, float rewardRatio) {
        this(id, rewardRatio, 0);
    }

    @Override
    public void exec() {
        if (lock.tryLock()) {
            try {
                WorldMissionInfo info = WorldStageService.instance.findWorldMission(gid);
                if (info == null) {
                    LoggerService.error("WorldMissionFinishedEvent mission gid="+gid+" info == null");
                    return;
                }
                for (int index = 1; index <= 5; index++) {
                    int finishTime;
                    switch (index) {
                    case 1:
                        finishTime = info.getTarget1FinishTime();
                        break;
                    case 2:
                        finishTime = info.getTarget2FinishTime();
                        break;
                    case 3:
                        finishTime = info.getTarget3FinishTime();
                        break;
                    case 4:
                        finishTime = info.getTarget4FinishTime();
                        break;
                    case 5:
                        finishTime = info.getTarget5FinishTime();
                        break;
                    default:
                        LoggerService.error("WorldMissionFinishedEvent error! mission gid= {} index error! index={}", gid, index);
                        return;
                    }
                    if (finishTime > 0) {
                        WorldStageService.instance.sendWorldMissionReward(gid, index, rewardRatio);
                    }
                }
            } finally {
                lock.unlock();
            }
        } else {
            ScheduleEventManager.instance.submit(new WorldMissionFinishedEvent(gid, rewardRatio, 5000L));
        }
    }

    @Override
    public String getId() {
        return "w_mission_finished_" + gid;
    }

}