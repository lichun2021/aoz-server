package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserSeaShop2;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserSeaShopService2;
import com.camelgames.tools.Time;

public class RefreshSeaShopEvent2 extends ScheduleEvent {

    private long userId;

    public RefreshSeaShopEvent2(long userId, long nextRefreshTime) {
        super(nextRefreshTime - Time.nowLong());
        this.userId = userId;
    }

    @Override
    public void exec() {
        try {
            CommonResponse.getUpdate(userId).seaShopRefresh2 = 1;
        } catch (Exception exp) {
            LoggerService.error(this.getId() + "  , " + exp.getMessage());
        } finally {
            UserSeaShop2 sea = UserSeaShopService2.instance.findUserSeaShop(userId);
            if (sea != null)
                ScheduleEventManager.instance.submit(new RefreshSeaShopEvent2(userId, Time.nowLong() + GlobalConf.instance.getSeaShopRefreshInterval2()));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.userId;
    }

}
