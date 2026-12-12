package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class RefreshUserDailyEvent extends ScheduleEvent {

    private long userId;

    public RefreshUserDailyEvent(long userId, long delaytime) {
        //增加一定的随机延迟，避免在跨天的时候在某个点所有人都在刷新
        super(delaytime + (int) (3000 * Math.random()));
        this.userId = userId;
    }

    @Override
    public void exec() {
    	LoggerService.debug("RefreshUserDailyEvent userId:{},isOnline:{}",userId,WorldUserManager.getInstance().isOnline(userId));
        if (WorldUserManager.getInstance().isOnline(userId)) {
            HeroService.instance.refreshCommonRecruit(userId);
            TitanService.instance.refreshGoldBuyStamina(userId);
//            ZombiePetService.instance.refreshZombiePetExploreRewards(userId);
//            ZombiePetService.instance.dailyReset(userId);
            //理论上，这里还应该再启动一个event,以便处理玩家在线24个小时不login的情况，只不过这种情况太少了
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.userId;
    }

}
