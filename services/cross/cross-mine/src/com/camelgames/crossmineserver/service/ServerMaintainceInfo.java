package com.camelgames.crossmineserver.service;

public class ServerMaintainceInfo {
    private int serverId;
    /**
     * 当前维护状态
     */
    private boolean maintaince = false;
    /**
     * maintaince=true的时候有意义
     * 
     * 当前维护类型
     */
    private int currentMaitainceType;

    /**
     * maintaince=false的时候有意义
     * 
     * 
     * 下一次维护的类型
     */
    private int nextMaintainceType;

    /**
     * maintaince=false的时候有意义
     * 
     * 下一次维护的开始时间
     */
    private long nextStartTime;

    /**
     * maintaince=true的时候有意义
     * 
     * 本次维护结束的时间
     */
    private long currentFinishTime;

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public boolean isMaintaince() {
        return maintaince;
    }

    public void setMaintaince(boolean maintaince) {
        this.maintaince = maintaince;
    }

    public int getCurrentMaitainceType() {
        return currentMaitainceType;
    }

    public void setCurrentMaitainceType(int currentMaitainceType) {
        this.currentMaitainceType = currentMaitainceType;
    }

    public int getNextMaintainceType() {
        return nextMaintainceType;
    }

    public void setNextMaintainceType(int nextMaintainceType) {
        this.nextMaintainceType = nextMaintainceType;
    }

    public long getNextStartTime() {
        return nextStartTime;
    }

    public void setNextStartTime(long nextStartTime) {
        this.nextStartTime = nextStartTime;
    }

    public long getCurrentFinishTime() {
        return currentFinishTime;
    }

    public void setCurrentFinishTime(long currentFinishTime) {
        this.currentFinishTime = currentFinishTime;
    }

}
