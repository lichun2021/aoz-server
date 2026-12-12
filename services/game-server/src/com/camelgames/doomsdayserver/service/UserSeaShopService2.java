package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSeaShop2;
import com.camelgames.doomsdayserver.bean.oplog.OperateSeaShop2Log;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.SeaBuyConf2;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.RefreshSeaShopEvent2;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;

public class UserSeaShopService2 {

    public static UserSeaShopService2 instance;

    protected GameStorageManager storageManager;

    public UserSeaShopService2() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserSeaShop2 userSeaShop2) {
        this.storageManager.create(userSeaShop2);
    }

    public void delete(UserSeaShop2 userSeaShop2) {
        this.storageManager.delete(userSeaShop2);
    }

    public void update(UserSeaShop2 userSeaShop2) {
        this.storageManager.update(userSeaShop2);
    }

    public UserSeaShop2 findUserSeaShop(long id) {
        return this.storageManager.getCross(UserSeaShop2.class, id);
    }

    public void processLogin(UserInfo userInfo) {
        UserSeaShop2 sea = this.findUserSeaShop(userInfo.getId());
        if (sea == null) {
            sea = new UserSeaShop2();
            sea.setUserId(userInfo.getId());
            this.create(sea);
            CommonResponse.getUpdate(userInfo.getId()).seaShopRefresh2 = 1;
        }

        refresh(sea);


        ScheduleEventManager.instance.submit(new RefreshSeaShopEvent2(userInfo.getId(), sea.getNextRefreshTime()));
    }

    public void refresh(UserSeaShop2 sea) {

        boolean needUpdate = false;
        if (sea.needRefresh()) {
            sea.refresh();
            needUpdate = true;
            CommonResponse.getUpdate(sea.getUserId()).seaShopRefresh2 = 1;
        } else {
            CommonResponse.getUpdate(sea.getUserId()).seaShopRefresh2 = 0;
        }

        if (sea.needReset()) {
            sea.clearResetInfo();
            needUpdate = true;
        }
        if (needUpdate)
            this.update(sea);
    }

    public int getResetMojo(long userId) {
        UserSeaShop2 sea = this.findUserSeaShop(userId);
        if (sea.needReset()) {
            sea.clearResetInfo();
            this.update(sea);
        }
        int maxResetTimes = GlobalConf.instance.getSeaShopResetMojo().size();
        int times = sea.getResetTimes() >= maxResetTimes ? maxResetTimes - 1 : sea.getResetTimes();
        return GlobalConf.instance.getSeaShopResetMojo().get(times);
    }
    
    public void logOperateSeaShop2Op(long userId, int gid, int level, int count, int price ,int opType) {
        OperateSeaShop2Log log = new OperateSeaShop2Log();
        log.setUserId(userId);
        log.setGid(gid);
        log.setLevel(level);
        log.setCount(count);
        log.setPrice(price);
        log.setOpType(opType);
        this.storageManager.create(log);
    }
    
    public void addSeaShop2BuyLog(SeaBuyConf2 conf,long userId) {
        try {
            RewardLog log = new RewardLog(conf.getGid(), conf.getLevel(), conf.getCount(), String.valueOf(conf.getCurPrice()));
            log.setLogName("SeaShop2Buy");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add SeaShop2Buy log error");
        }
    }
}
