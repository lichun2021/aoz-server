package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.UserEndlessShop;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TowerDefenceService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class RefreshEndlessShopEvent extends ScheduleEvent {

    private long userId;

    public RefreshEndlessShopEvent(long userId, long nextRefreshTime) {
        super(nextRefreshTime - Time.nowLong() + (long) (10 * 1000 * Math.random())); //加一个几秒的随机，减轻同一时刻服务器压力
        this.userId = userId;
    }

    @Override
    public void exec() {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) { //有可能是已经跳服的玩家
            LoggerService.debug("RefreshEndLessShopEvent, find not local user!user={}", userId);
        } else if (!WorldUserManager.getInstance().isOnline(userId)) { //对于非在线的玩家，当玩家重新登录的时候也会触发自动刷新的操作
            LoggerService.debug("RefreshEndLessShopEvent, find not online user!user={}", userId);
        } else {
            UserEndlessShop shop = TowerDefenceService.instance.findUserEndlessShop(userId);
            if (shop != null) {
                shop.refresh();
                TowerDefenceService.instance.updateEndlessShop(shop);
                ScheduleEventManager.instance.submit(new RefreshEndlessShopEvent(userId, Time.nowLong() + GlobalConf.instance.getEndlessShopRefreshInterval()));
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.userId;
    }

    @Override
    public void onFailed(Throwable e) {
        LoggerService.error("RefreshEndLessShopEvent onFailed!user=" + userId, e);
        ScheduleEventManager.instance.submit(new RefreshEndlessShopEvent(userId, Time.nowLong() + GlobalConf.instance.getEndlessShopRefreshInterval()));
    }

}
