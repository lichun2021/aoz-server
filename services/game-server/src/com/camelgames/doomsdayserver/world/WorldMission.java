package com.camelgames.doomsdayserver.world;

import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.bean.WorldMissionInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.WorldMissionConf;

public class WorldMission extends WorldEntity {

    private long currentNum;
    private long target1;
    private long target2;
    private long target3;
    private long target4;
    private long target5;
    private float rewardRatio;

    private int target1FinishTime;
    private int target2FinishTime;
    private int target3FinishTime;
    private int target4FinishTime;
    private int target5FinishTime;

    private int missionType;

    public WorldMission(int gid) {
        this.id = gid;
    }

    public WorldMission() {

    }

    @Override
    protected WorldEntity copyTo() {
        WorldMission obj = new WorldMission();
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldMission obj = (WorldMission) entity;
        this.id = obj.id;
        this.currentNum = obj.currentNum;
        this.target1 = obj.target1;
        this.target2 = obj.target2;
        this.target3 = obj.target3;
        this.target4 = obj.target4;
        this.target5 = obj.target5;
        this.rewardRatio = obj.rewardRatio;
        this.target1FinishTime = obj.target1FinishTime;
        this.target2FinishTime = obj.target2FinishTime;
        this.target3FinishTime = obj.target3FinishTime;
        this.target4FinishTime = obj.target4FinishTime;
        this.target5FinishTime = obj.target5FinishTime;
        this.missionType = obj.missionType;
    }

    @Override
    protected ReentrantLock getLock() {
        return WorldMissionManager.getInstance().getWorldMissionLock(this.id);
    }

    public void fillData(WorldMissionInfo info) {
        this.currentNum = info.getCurrentNum();
        this.target1 = info.getTarget1();
        this.target2 = info.getTarget2();
        this.target3 = info.getTarget3();
        this.target4 = info.getTarget4();
        this.target5 = info.getTarget5();

        this.rewardRatio = info.getRewardRatio();
        this.target1FinishTime = info.getTarget1FinishTime();
        this.target2FinishTime = info.getTarget2FinishTime();
        this.target3FinishTime = info.getTarget3FinishTime();
        this.target4FinishTime = info.getTarget4FinishTime();
        this.target5FinishTime = info.getTarget5FinishTime();
        
        WorldMissionConf conf = ConfigManager.getInstance().getWorldMissionConfMap().get(info.getGid());
        this.missionType = conf.getTaskType();
    }

    public long getCurrentNum() {
        return currentNum;
    }

    public long getTarget1() {
        return target1;
    }

    public long getTarget2() {
        return target2;
    }

    public long getTarget3() {
        return target3;
    }
    
    public long getTarget4() {
        return target4;
    }

    
    public long getTarget5() {
        return target5;
    }


    public float getRewardRatio() {
        return rewardRatio;
    }

    public int getTarget1FinishTime() {
        return target1FinishTime;
    }

    public int getTarget2FinishTime() {
        return target2FinishTime;
    }

    public int getTarget3FinishTime() {
        return target3FinishTime;
    }
    
    public int getTarget4FinishTime() {
        return target4FinishTime;
    }
    
    public int getTarget5FinishTime() {
        return target5FinishTime;
    }

    public boolean isFinished() {
        return target5FinishTime > 0;
    }

    public int getMissionType() {
        return missionType;
    }

}
