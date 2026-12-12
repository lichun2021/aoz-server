package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomBuff;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomBuffService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class FinishKingdomBuffEvent extends ScheduleEvent {

    private int gid;
    
    public FinishKingdomBuffEvent(int gid, long finishTime) {
        super(finishTime - Time.nowLong());
        this.gid = gid;
    }
    
    @Override
    public void exec() {
        KingdomBuff buff = KingdomBuffService.instance.findBuff(gid);
        if (buff != null) {
            if (buff.getExpireTime() > Time.nowLong()) {
                ScheduleEventManager.instance.submit(new FinishKingdomBuffEvent(gid, buff.getExpireTime()));
                return;
            }
            KingdomBuffService.instance.delete(buff);
            List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : users) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                CityService.instance.refreshUserEffects(user);
            }
        }
    }
    
    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + gid;
    }

}
