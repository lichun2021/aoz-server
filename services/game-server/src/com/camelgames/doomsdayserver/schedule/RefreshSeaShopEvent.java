package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserSeaShop;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgODManager;
import com.camelgames.doomsdayserver.service.UserSeaShopService;
import com.camelgames.tools.Time;

public class RefreshSeaShopEvent extends ScheduleEvent {

    private long userId;

    public RefreshSeaShopEvent(long userId, long nextRefreshTime) {
        super(nextRefreshTime - Time.nowLong());
        this.userId = userId;
    }

    @Override
    public void exec() {
        try {
            CommonResponse.getUpdate(userId).seaShopRefresh = 1;
            OfflineMsgODManager.tryPushSeaShopRefreshMsg(userId);
        } catch (Exception exp) {
            LoggerService.error(this.getId() + "  , " + exp.getMessage());
        } finally {
            UserSeaShop sea = UserSeaShopService.instance.findUserSeaShop(userId);
            if (sea != null)
                ScheduleEventManager.instance.submit(new RefreshSeaShopEvent(userId, Time.nowLong() + GlobalConf.instance.getSeaShopRefreshInterval()));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.userId;
    }

}
