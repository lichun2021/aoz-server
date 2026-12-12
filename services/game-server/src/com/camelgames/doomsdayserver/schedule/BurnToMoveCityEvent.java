package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class BurnToMoveCityEvent extends ScheduleEvent {

    private long userId;
    private int finishTime;

    @Override
    public void exec() {
        if (!WorldUserManager.getInstance().isLocalUser(this.userId)) {
            return;
        }
        if (WorldUserManager.getInstance().hasBattleTroop(this.userId)) {
            ScheduleEventManager.instance.submit(new BurnToMoveCityEvent(userId, this.finishTime + 60));
        } else {
            TroopService.instance.safeRemoveTroops(userId);
            WallService.instance.burnToMove(userId);
        }
    }

    public BurnToMoveCityEvent(long userId, int finishTime) {
        super(finishTime * Time.Second - Time.nowLong());
        this.finishTime = finishTime;
        this.userId = userId;
    }

}
