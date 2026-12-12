package com.camelgames.doomsdayserver.world;

import java.util.concurrent.locks.ReentrantLock;

public class WorldAllianceBossState extends WorldEntity {
    private long id;
    private long activityStateId;// 第几届boss战,activityState
    private long allianceId;
    private long startTime;
    private long endTime;
    private int wave;// 第几波怪物
    // 1:活动生效,2:活动已经结束
    private int state;// 状态标识是否处理了活动结束事件
    // 是否发奖,标识本联盟的成员是否完成发奖
    private boolean isSendReward;

    // 联盟积分
    private int score;

    @Override
    protected WorldEntity copyTo() {
        WorldAllianceBossState copy = new WorldAllianceBossState();
        copy.copyFrom(this);
        return copy;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldAllianceBossState state = (WorldAllianceBossState) entity;
        this.id = state.id;
        this.activityStateId = state.activityStateId;
        this.allianceId = state.allianceId;
        this.startTime = state.startTime;
        this.endTime = state.endTime;
        this.wave = state.wave;
        this.state = state.state;
        this.isSendReward = state.isSendReward;
        this.score = state.score;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

}
