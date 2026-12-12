package com.camelgames.doomsdayserver.cross;

import com.camelgames.tools.Time;

public class AlliBattleServerStatus {
    long battleServerId;
    long lastCheckHealTime;
    long lastSuccessTime;
    int failedCount;
    boolean isSuccess;
    private static final int max_failed_count = 3;

    public long getBattleServerId() {
        return battleServerId;
    }

    public void setBattleServerId(long battleServerId) {
        this.battleServerId = battleServerId;
    }

    public long getLastCheckHealTime() {
        return lastCheckHealTime;
    }

    public void setLastCheckHealTime(long lastCheckHealTime) {
        this.lastCheckHealTime = lastCheckHealTime;
    }

    public long getLastSuccessTime() {
        return lastSuccessTime;
    }

    public void setLastSuccessTime(long lastSuccessTime) {
        this.lastSuccessTime = lastSuccessTime;
    }

    public int getFailedCount() {
        return failedCount;
    }

    public void setFailedCount(int failedCount) {
        this.failedCount = failedCount;
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public void setSuccess(boolean isSuccess) {
        this.isSuccess = isSuccess;
    }

    public void markValid() {
        this.isSuccess = true;
        this.failedCount = 0;
        this.lastSuccessTime = Time.nowLong();

    }

    public void markFailed() {
        this.failedCount = this.failedCount + 1;
        if (this.failedCount >= max_failed_count) {
            this.isSuccess = false;
        }

    }

}
