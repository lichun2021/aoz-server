package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.tools.Time;

public class FinishFarmHighEnergeOreEvent extends ScheduleEvent {
    long userId;
    long troopId;

    @Override
    public void exec() {
        TroopInfo troop = TroopService.instance.getTroopInfo(userId, troopId);
        if (troop != null) {
            FarmService.instance.finishFarmHighEnergeOre(troop, MarchTimeType.Calc);
        } else {
            //类似玩家主动回撤之类的，所以只需要记录debug日志即可
            LoggerService.debug("FinishFarmHighEnergeOreEvent can not find troop! user={} troopId={}", userId, troopId);
        }
    }

    public FinishFarmHighEnergeOreEvent(long userId, long troopId, long finishFarmTime) {
        super(finishFarmTime - Time.nowLong());
        this.troopId = troopId;
        this.userId = userId;
    }

    @Override
    public void onFailed(Throwable e) {
        TroopInfo troop = TroopService.instance.getTroopInfo(userId, troopId);
        if (troop != null) {
            TroopService.instance.withdraw(troop, MarchTimeType.Calc);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + troopId;
    }
}
