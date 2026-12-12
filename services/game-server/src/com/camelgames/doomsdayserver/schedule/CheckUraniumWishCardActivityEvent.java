package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.tools.Time;

public class CheckUraniumWishCardActivityEvent extends ScheduleEvent {

    private final long id;

    public CheckUraniumWishCardActivityEvent(long id, long delay) {
        super(delay);
        this.id = id;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), id);
    }

    @Override
    public void exec() {
        long now = Time.nowLong();
        LoggerService.debug("CheckUraniumWishCardActivityEvent begin {}", id);
        // UraniumWishCardActivityService.instance.checkReturnUranium(userId);
        UraniumWishCardActivityService.instance.checkReturnUranium(id);
        LoggerService.debug("CheckUraniumWishCardActivityEvent end {} cost {}ms", id, (Time.nowLong() - now));
    }

    @Override
    public void onFailed(Throwable e) {
        LoggerService.error("CheckUraniumWishCardActivityEvent activity {} failed", id);
        ScheduleEventManager.instance.submit(new CheckUraniumWishCardActivityEvent(id, 5 * Time.Minute));
    }
}
