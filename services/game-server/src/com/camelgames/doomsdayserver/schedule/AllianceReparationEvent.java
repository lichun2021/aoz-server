package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.bean.AllianceReparation;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserProtectService;

public class AllianceReparationEvent extends ScheduleEvent {
	long allianceId;
	long userId;
	int protectLevel;
    List<Reward> cost;
    int deathTime;
	int woundedTime;
	
    
    public AllianceReparationEvent(long userId, long allianceId, int protectLevel, int deathTime, int woundedTime,List<Reward> cost, long duration) {
        super(duration);
        this.userId = userId;
        this.allianceId = allianceId;
        this.protectLevel = protectLevel;
        this.deathTime = deathTime;
        this.woundedTime = woundedTime;
        this.cost = cost;
    }
    
    @Override
    public void exec() {
        
    }

    @Override
    public void onFailed(Throwable e) {
    	
    }

    @Override
    public String getId() {
        return AllianceReparationEvent.class.getSimpleName() + userId;
    }
}
