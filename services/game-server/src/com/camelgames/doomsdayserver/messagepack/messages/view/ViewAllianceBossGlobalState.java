package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.tools.Time;

public class ViewAllianceBossGlobalState {
    private long id;
    private long startTime;
    private long endTime;
    private boolean hasSendReward;
    private long rewardTime;
    private boolean hasSendUnopenMail;
    

    public long getId() {
        return id;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public boolean isOpenValidTime() {
        long now = Time.nowLong();
        return now >= startTime && now <= endTime;
    }

    public boolean isFinish() {
        return hasSendReward;
    }

    public boolean isHasSendReward() {
        return hasSendReward;
    }

    public void setHasSendReward(boolean hasSendReward) {
        this.hasSendReward = hasSendReward;
    }
    
    

    public void setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
    }

    public long getRewardTime() {
        return rewardTime;
    }

    public boolean isViewValidTime() {
        long now = Time.nowLong();
        return now >= startTime && now <= rewardTime;
    }

    public boolean isHasSendUnopenMail() {
        return hasSendUnopenMail;
    }

    public void setHasSendUnopenMail(boolean hasSendUnopenMail) {
        this.hasSendUnopenMail = hasSendUnopenMail;
    }
}
