package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.MonthCardShop;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSeaShop;
import com.camelgames.doomsdayserver.bean.UserShopin;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.SeaShopConfManager;
import com.camelgames.doomsdayserver.configs.ShopinResConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShopin;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.RefreshSeaShopEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class UserSeaShopService {

    public static UserSeaShopService instance;

    protected GameStorageManager storageManager;

    public UserSeaShopService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserSeaShop userSeaShop) {
        this.storageManager.create(userSeaShop);
    }

    public void delete(UserSeaShop userSeaShop) {
        this.storageManager.delete(userSeaShop);
    }

    public void update(UserSeaShop userSeaShop) {
        this.storageManager.update(userSeaShop);
    }

    public UserSeaShop findUserSeaShop(long id) {
        return this.storageManager.getCross(UserSeaShop.class, id);
    }

    public void processLogin(UserInfo userInfo) {
        UserSeaShop sea = this.findUserSeaShop(userInfo.getId());
        if (sea == null) {
            sea = new UserSeaShop();
            sea.setUserId(userInfo.getId());
            this.create(sea);
            CommonResponse.getUpdate(userInfo.getId()).seaShopRefresh = 1;
        }

        refresh(sea);

        tryRefreshMonthCardShop(userInfo.getId());
        tryRefreshUserShopin(userInfo);

        ScheduleEventManager.instance.submit(new RefreshSeaShopEvent(userInfo.getId(), sea.getNextRefreshTime()));
    }

    public void refresh(UserSeaShop sea) {

        boolean needUpdate = false;
        if (sea.needRefresh()) {
            sea.refresh();
            needUpdate = true;
            CommonResponse.getUpdate(sea.getUserId()).seaShopRefresh = 1;
        } else {
            CommonResponse.getUpdate(sea.getUserId()).seaShopRefresh = 0;
        }

        if (sea.needReset()) {
            sea.clearResetInfo();
            needUpdate = true;
        }
        if (sea.getShopExchange().size() < SeaShopConfManager.getExchangeListSize()) {
            sea.setShopExchange(SeaShopConfManager.randomExchangeList());
            needUpdate = true;
        }
        if (needUpdate)
            this.update(sea);
    }

    public int getResetMojo(long userId) {
        UserSeaShop sea = this.findUserSeaShop(userId);
        if (sea.needReset()) {
            sea.clearResetInfo();
            this.update(sea);
        }
        int maxResetTimes = GlobalConf.instance.getSeaShopResetMojo().size();
        int times = sea.getResetTimes() >= maxResetTimes ? maxResetTimes - 1 : sea.getResetTimes();
        return GlobalConf.instance.getSeaShopResetMojo().get(times);
    }

    public void createMonthCardShop(MonthCardShop monthCardShop) {
        this.storageManager.create(monthCardShop);
    }

    public void updateMonthCardShop(MonthCardShop monthCardShop) {
        this.storageManager.update(monthCardShop);
    }

    public MonthCardShop findMonthCardShop(long userId) {
        return this.storageManager.getCross(MonthCardShop.class, userId);
    }

    public MonthCardShop tryRefreshMonthCardShop(long userId) {
        MonthCardShop shop = this.findMonthCardShop(userId);
        if (shop == null) {
            shop = new MonthCardShop();
            shop.setUserId(userId);
            shop.reset();
            this.createMonthCardShop(shop);
        }
        if (!Time.isSameWeek(shop.getRefreshTime() * Time.Second, Time.nowLong())) {
            shop.setRefreshTime(Time.nowInt());
            shop.reset();
            this.updateMonthCardShop(shop);
        }
        return shop;
    }

    public void createUserShopin(UserShopin shopin) {
        this.storageManager.create(shopin);
    }

    public void updateUserShopin(UserShopin shopin) {
        this.storageManager.update(shopin);
    }

    public UserShopin findUserShopin(long userId) {
        return this.storageManager.getCross(UserShopin.class, userId);
    }

    public void tryRefreshUserShopin(UserInfo user) {
        Building store = CityService.instance.getMaxLevelBuilding(user, GlobalType.cityStore.id());
        if (store == null || store.getLevel() < GlobalConf.instance.getShopinOpenLevel())
            return;
        UserShopin shopin = this.findUserShopin(user.getId());
        if (shopin == null) {
            shopin = new UserShopin();
            shopin.setUserId(user.getId());
            this.createUserShopin(shopin);
        }
        if (Time.isSameDay(shopin.getRefreshTime() * Time.Second, Time.nowLong())) {
            return;
        }
        shopin.setRefreshTime(Time.nowInt());

        Map<Integer, ShopinResConf> confMap = ConfigManager.getInstance().getShopinResConfMap();
        ShopinResConf conf = confMap.get(store.getLevel());
        if (conf == null) {
            int maxId = GameUtility.max(confMap.keySet());
            conf = confMap.get(maxId);
        }
        shopin.setTotalNum(GlobalConf.instance.getShopinBuyLimit());
        shopin.setFreeNum(conf.getFreeTimes());
        shopin.setFood(conf.getFood());
        shopin.setFoodNum(0);
        shopin.setOil(conf.getWood());
        shopin.setOilNum(0);
        shopin.setIron(conf.getStone());
        shopin.setIronNum(0);
        shopin.setRareEarth(conf.getIron());
        shopin.setRareEarthNum(0);
        shopin.setHighEnergeOre(conf.getHighEnergeOre());
        shopin.setHighEnergeOreNum(0);
        this.updateUserShopin(shopin);
    }

    public ViewShopin createViewShopin(long userId) {
        UserShopin shopin = UserSeaShopService.instance.findUserShopin(userId);
        if (shopin == null) {
            return null;
        }
        ViewShopin view = new ViewShopin();
        view.freeTimes = shopin.getFreeNum();
        view.totalTimes = shopin.getTotalNum();

        List<Integer> gids = Lists.newArrayList(GlobalType.food.id(), GlobalType.oil.id(), GlobalType.iron.id(), GlobalType.rareEarth.id(), GlobalType.highEnergeOre.id());
        for (int gid : gids) {
            int amount = shopin.getResAmount(gid);
            if (amount > 0) {
                view.res.add(gid);
                view.res.add(amount);
                view.res.add(shopin.getResPrices(gid));
            }
        }
        return view;
    }

    public int randomShopinCritRatio(List<Integer> list) {
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int idx = 0; idx < list.size(); idx += 2) {
            fac.add(list.get(idx), list.get(idx + 1));
        }
        return fac.isEmpty() ? 0 : fac.get();
    }

    public int getShopinFreeTimes(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        tryRefreshUserShopin(user);
        UserShopin shopin = UserSeaShopService.instance.findUserShopin(userId);
        return shopin == null ? 0 : shopin.getFreeNum();
    }

    public void addShopinLog(long userId, int prices, List<Reward> rewards) {
        try {
            RewardLog costlog = new RewardLog(GlobalType.freeMojo.id(), 0, prices);
            costlog.setLogName(prices == 0 ? "shopin_free" : "shopin_paid");
            RequestContext.addRewardLog(userId, costlog);

            for (Reward reward : rewards) {
                RewardLog rewardlog = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), String.valueOf(prices));
                rewardlog.setLogName(prices == 0 ? "shopin_free_reward" : "shopin_paid_reward");
                RequestContext.addRewardLog(userId, rewardlog);
            }
        } catch (Exception e) {
            LoggerService.error("add shopin_log error");
        }
    }

}
