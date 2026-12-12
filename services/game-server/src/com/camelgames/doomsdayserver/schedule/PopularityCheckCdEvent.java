package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class PopularityCheckCdEvent extends ScheduleEvent{
    
    private final long userId;
    
    public PopularityCheckCdEvent(long delay, long userId) {
        super(delay);
        this.userId = userId;
    }
    
    @Override
    public void exec() {
        try {
            long start = Time.nowLong();
            LoggerService.debug("PopularityCheckCdEvent start.");
            PopularityService.instance.refreshUserPopularity(userId);
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.userId);
            if (!worldUser.hasAlliance()) {
                // 可能退盟
                LoggerService.debug("PopularityCheckCdEvent end. user {} not join alliance. cost {}ms..", userId, Time.nowLong() - start);
                return;
            }
            long allianceId = worldUser.getAllianceId();
            WorldAllianceLockManager.getInstance().lockAlliance(allianceId);
            PopularityService.instance.refreshAlliancePopularity(allianceId);
            PopularityService.instance.sendAllianceReward(allianceId);
            LoggerService.debug("PopularityCheckCdEvent end. user {} cost {}ms.", userId, Time.nowLong() - start);
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public String getId() {
        return PopularityCheckCdEvent.class.getSimpleName() + "_" + userId;
    }

}
