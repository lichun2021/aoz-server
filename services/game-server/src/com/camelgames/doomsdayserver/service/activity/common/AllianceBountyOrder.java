package com.camelgames.doomsdayserver.service.activity.common;

public class AllianceBountyOrder {
    private long activityId;
    private long allianceId;
    private long bounty;
    private long updateTime;
    
    public AllianceBountyOrder(long activityId, long allianceId, long bounty, long updateTime) {
        this.activityId = activityId;
        this.allianceId = allianceId;
        this.bounty = bounty;
        this.updateTime = updateTime;
    }
    
    public long getActivityId() {
        return activityId;
    }
    
    public long getAllianceId() {
        return allianceId;
    }
    
    public long getBounty() {
        return bounty;
    }
    
    public long getUpdateTime() {
        return updateTime;
    }
}
