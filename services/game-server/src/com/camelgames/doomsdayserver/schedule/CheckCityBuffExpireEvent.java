package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUserManager;

import java.util.List;

public class CheckCityBuffExpireEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            //这一个方法主要处理的是因为跨服之类操作导致没有正常FinishCityBuffEvent产生的问题
            List<CityBuff> buffs = CityBuffService.instance.findAllExpireBuff();
            for (CityBuff buff : buffs) {
                if (WorldUserManager.getInstance().isLocalUser(buff.getUserId()) && !buff.isTakeEffect()) {
                    ScheduleEventManager.instance.submit(new FinishCityBuffEvent(buff.getUserId(), buff.getGid(), buff.getExpireTime()));
                    LoggerService.error("find unhandle city buff!user={}, gid={}, expiretime={}", buff.getUserId(), buff.getGid(), buff.getExpireTime());
                }
            }
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error " + e.getMessage());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
