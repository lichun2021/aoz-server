package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.WallInfo;
import com.camelgames.doomsdayserver.service.WallService;
import com.camelgames.tools.Time;

public class FinishWallBurnEvent extends ScheduleEvent {
    long userId;
    int finishTime;

    @Override
    public void exec() {
        WallInfo wall = WallService.instance.getWallInfoByUid(userId);
        if (wall.isBurning() && finishTime == wall.getFinishBurnTime()) {// 提前灭火了
            if (wall.getHp() <= 0) {
                new BurnToMoveCityEvent(userId, Time.nowInt()).exec();
            } else {
                WallService.instance.finishBurning(userId);
            }
        }
    }

    public FinishWallBurnEvent(long userId, int finishTime) {
        super(finishTime * Time.Second - Time.nowLong());
        this.finishTime = finishTime;
        this.userId = userId;
    }

    @Override
    public void onFailed(Throwable e) {
    }
    
    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId + "_" + finishTime;
    }
}
