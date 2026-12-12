package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.configs.HeroLotteryActivityConf;
import com.camelgames.doomsdayserver.service.HeroLotteryActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.HeroLotteryActivityManager;
import com.camelgames.tools.Time;

public class CheckHeroLotteryActivityEvent extends ScheduleEvent {

    private final long activityId;

    public CheckHeroLotteryActivityEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @Override
    public void exec() {
        LoggerService.debug("CheckHeroLotteryActivityEvent activity id {} begin.", this.activityId);
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getConfById(this.activityId);
        if (activityConf == null) {
            LoggerService.error("CheckHeroLotteryActivityEvent cannot find HeroLotteryActivityConf, activity id {}.", this.activityId);
            return;
        }
        HeroLotteryActivityService.instance.checkCoin(activityConf);
        LoggerService.debug("CheckHeroLotteryActivityEvent end.", this.activityId);
    }

    @Override
    public void onFailed(Throwable e) {
        LoggerService.error("CheckHeroLotteryActivityEvent activity id {} failed.", this.activityId);
        ScheduleEventManager.instance.submit(new CheckHeroLotteryActivityEvent(this.activityId, 5 * Time.Minute));
    }
}
