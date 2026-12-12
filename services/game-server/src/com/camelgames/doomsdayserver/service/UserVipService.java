package com.camelgames.doomsdayserver.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.FadeCardInfo;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserVip;
import com.camelgames.doomsdayserver.bean.WeekCardInfo;
import com.camelgames.doomsdayserver.bean.mail.WeekCardVipMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.VipConf;
import com.camelgames.doomsdayserver.configs.WeekCardVipConf;
import com.camelgames.doomsdayserver.configs.WeekCardVipConfManager;
import com.camelgames.doomsdayserver.configs.XpManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWeekCardVip;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class UserVipService {

    public static UserVipService instance;

    protected GameStorageManager storageManager;

    public UserVipService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserVip userVip) {
        this.storageManager.create(userVip);
    }

    public void update(UserVip userVip) {
        this.storageManager.update(userVip);
    }

    public void delete(UserVip userVip) {
        this.storageManager.delete(userVip);

    }

    public UserVip find(long userId) {
        return this.storageManager.getCross(UserVip.class, userId);
    }

    public void processLogin(UserInfo user) {
        int MaxLoginTimes = 7;
        UserVip vip = this.find(user.getId());
        int loginTimes = 1;
        if (vip == null) {
            vip = new UserVip();
            vip.setUserId(user.getId());
            vip.setLevel(UserVip.NOT_OPEN);
            vip.setLastLoginTime(Time.nowLong());
            vip.setLoginTimes(loginTimes);

            this.create(vip);

            int increaseXp = ConfigManager.getInstance().getVipXpConfMap().get(loginTimes).getXp();
            increaseXp(vip, increaseXp, "login");
        } else {
            long now = Time.nowLong();
            long lastLoginTime = vip.getLastLoginTime();

            if (Time.isSameDay(lastLoginTime, now)) {
                return;
            }

            if (Time.isNextDay(now, lastLoginTime)) {
                if (vip.getLoginTimes() >= MaxLoginTimes) {
                    loginTimes = MaxLoginTimes;
                } else {
                    loginTimes = vip.getLoginTimes() % MaxLoginTimes + 1;
                }
            } else {
                loginTimes = 1;
            }

            int increaseXp = ConfigManager.getInstance().getVipXpConfMap().get(loginTimes).getXp();

            vip.setLastLoginTime(now);
            vip.setLoginTimes(loginTimes);

            increaseXp(vip, increaseXp, "login");
        }
        checkVipMailTime(vip);
    }

    public void increaseXp(UserVip vip, int increaseXp, String desc) {
        if (increaseXp == 0 || vip.getLevel() == XpManager.instance.getMaxVipLevel())
            return;

        UserInfo user = AccountService.instance.getUserInfo(vip.getUserId());

        int oldLevel = vip.getLevel();
        int oldXp = vip.getXp();

        int newLevel = oldLevel;
        Map<Integer, VipConf> confMap = ConfigManager.getInstance().getVipConfMap();

        Map<Integer, Integer> map = Maps.newHashMap();

        int temp = 0;
        for (Entry<Integer, VipConf> ent : confMap.entrySet()) {
            temp += ent.getValue().getXp();
            map.put(ent.getKey(), temp);
        }

        map.put(UserVip.NOT_OPEN, 0);

        int totalXp = vip.getXp() + increaseXp;
        for (int lvl = UserVip.NOT_OPEN; lvl <= oldLevel; lvl++) {
            if (confMap.containsKey(lvl)) {
                totalXp += confMap.get(lvl).getXp();
            }
        }

        for (int lvl = UserVip.NOT_OPEN; lvl <= GameUtility.max(map.keySet()); lvl++) {
            int min = map.get(lvl);
            int max = map.containsKey(lvl + 1) ? map.get(lvl + 1) : Integer.MAX_VALUE;

            if (min <= totalXp && totalXp < max) {
                totalXp -= min;
                newLevel = lvl;
            }
        }

        vip.setLevel(newLevel);
        vip.setXp(totalXp);

        if (vip.getLevel() > oldLevel) {
            CityBuffService.instance.increaseVipTime(user, Time.Day);

            WorldUserManager.getInstance().refreshUser(user.getId());

            CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createSimpleUserInfoView(user.getId());
            UserAchieveService.instance.recordAch(user.getId(), AchieveCate.UpgradeVip, null, null, null);
            NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.UpLevelVIP,vip.getLevel()+1);
        }
        CommonResponse.getUpdate(user.getId()).vipXp = vip.getXp();
        this.update(vip);
        OpenServerActivityService.instance.recordGatherResourceStarTroopQueue(user.getId());
        OpenServerActivityService.instance.recordActivateVIPAndMonthlyCardStar2(user.getId());
        addVipXpLog(user.getId(), oldLevel, oldXp, vip.getLevel(), vip.getXp(), increaseXp, desc);
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo userInfo) {
        if (CityBuffService.instance.isVipActive(userInfo.getId())) {
            UserVip userVip = UserVipService.instance.find(userInfo.getId());
            if (userVip != null && userVip.getLevel() != UserVip.NOT_OPEN) {
                VipConf conf = ConfigManager.getInstance().getVipConfMap().get(userVip.getLevel());
                if (conf != null) {
                    Map<Integer, Integer> map = new HashMap<Integer, Integer>();
                    for (int i = 0; i < conf.getEffect().size(); i += 2) {
                        int type = conf.getEffect().get(i);
                        int value = conf.getEffect().get(i + 1);
                        GameUtility.addAnyValue(map, type, value);
                    }
                    return map;
                }
            }
        }
        return null;
    }
    public int getTechEffectValue(UserInfo userInfo, TechEffectType type) {
        int value = 0;
        if (CityBuffService.instance.isVipActive(userInfo.getId())) {
            UserVip userVip = UserVipService.instance.find(userInfo.getId());
            if (userVip != null && userVip.getLevel() != UserVip.NOT_OPEN) {
                VipConf conf = ConfigManager.getInstance().getVipConfMap().get(userVip.getLevel());
                if (conf != null) {
                    for (int i = 0; i < conf.getEffect().size(); i += 2) {
                        if (conf.getEffect().get(i) == type.id()) {
                            value += conf.getEffect().get(i + 1);
                        }
                    }
                }
            }
        }
        return value;
    }

    public int getVipLevel(long userId) {
        UserVip userVip = UserVipService.instance.find(userId);
        return userVip == null ? UserVip.NOT_OPEN : userVip.getLevel();
    }

    public void addVipXpLog(long userId, int oldLevel, int oldXp, int newLevel, int newXp, int addXp, String desc) {
        try {
            RewardLog log = new RewardLog(oldLevel, oldXp, newLevel, String.valueOf(newXp), String.valueOf(addXp), desc);
            log.setLogName("vip_xp");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add increase vip xp log error");
        }
    }

    public void changeWeekCardVipXp(long userId, int increaseXp, long finishTime) {
        if (increaseXp == 0) {
            return;
        }
        UserVip vip = UserVipService.instance.find(userId);
        if (vip == null) {
            return;
        }

        /*int oldLvl = this.getWeekCardVipLevel(userId);*/

        int xp = vip.getWeekCardXp() + increaseXp;
        xp = Math.min(xp, GlobalConf.instance.getWeekCardMaxXp());
        xp = Math.max(xp, 0);
        vip.setWeekCardXp(xp);
        vip.setWeekCardTime(Math.max((int) (finishTime / Time.Second), vip.getWeekCardTime()));
        this.update(vip);
        CommonResponse.getUpdate(vip.getUserId()).weekCardVip = this.createWeekCardVipView(vip.getUserId());

        /*int newLvl = this.getWeekCardVipLevel(userId);
        if (increaseXp < 0) {
            if (oldLvl > newLvl) {
                WeekCardVipMail mail = new WeekCardVipMail();
                mail.setUserId(userId);
                mail.setReceiver(userId);
                mail.setMailType(MailType.WeekCardVip);
                mail.setCate(0);
                mail.setValue1("" + GlobalConf.instance.getWeekCardCheckDay());
                mail.setValue2("" + (-increaseXp));
                mail.setValue3("" + (oldLvl + 1));
                mail.setValue4("" + (newLvl + 1));
                MailService.instance.createNewMail(mail);
            } else {
                WeekCardVipMail mail = new WeekCardVipMail();
                mail.setUserId(userId);
                mail.setReceiver(userId);
                mail.setMailType(MailType.WeekCardVip);
                mail.setCate(1);
                mail.setValue1("" + GlobalConf.instance.getWeekCardCheckDay());
                mail.setValue2("" + (-increaseXp));
                MailService.instance.createNewMail(mail);
            }
        }*/
    }

    public ViewWeekCardVip createWeekCardVipView(long userId) {
        UserVip vip = UserVipService.instance.find(userId);
        if (vip != null) {
            ViewWeekCardVip view = new ViewWeekCardVip();
            view.level = getWeekCardVipLevel(userId);
            view.xp = Math.min(vip.getWeekCardXp(), GlobalConf.instance.getWeekCardMaxXp());
            for (WeekCardVipConf conf : ConfigManager.getInstance().getWeekCardVipConfMap().values()) {
                view.scores.add(conf.getXp());
            }
            view.zeroTime = (int) (vip.getWeekCardTime() + GlobalConf.instance.getWeekCardCheckDay() * Time.Day / Time.Second);
            return view;
        }
        return null;
    }

    public int getWeekCardVipLevel(long userId) {
        int lvl = 0;
        UserVip vip = this.find(userId);
        if (vip != null && vip.getWeekCardXp() > 0) {
            for (WeekCardVipConf conf : ConfigManager.getInstance().getWeekCardVipConfMap().values()) {
                if (vip.getWeekCardXp() >= conf.getXp()) {
                    lvl = conf.getLevel();
                }
            }
            if (vip.getWeekCardXp() >= WeekCardVipConfManager.maxXp()) {
                lvl = WeekCardVipConfManager.maxLvl();
            }
        }
        return lvl;
    }

    private void checkVipMailTime(UserVip vip) {
        long maxTime = 0;
        MonthCardInfo monthInfo = PaymentService.instance.getMonthCardInfo(vip.getUserId());
        if (monthInfo != null) {
            maxTime = Math.max(monthInfo.getEndTime(), maxTime);
        }
        List<FadeCardInfo> fadeInfos = FadeCardService.instance.getFadeCardInfoList(vip.getUserId());
        for (FadeCardInfo fadeInfo : fadeInfos) {
            maxTime = Math.max(fadeInfo.getEndTime(), maxTime);
        }
        List<WeekCardInfo> weekInfos = WeekCardService.instance.getWeekCardInfoList(vip.getUserId());
        for (WeekCardInfo weekInfo : weekInfos) {
            maxTime = Math.max(weekInfo.getEndTime(), maxTime);
        }
        if (maxTime == 0 || maxTime >= Time.nowLong() || maxTime <= vip.getVipMailTime()) {
            return;
        }
        vip.setVipMailTime(Time.nowLong());
        this.update(vip);

        WeekCardVipMail mail = new WeekCardVipMail();
        mail.setUserId(vip.getUserId());
        mail.setReceiver(vip.getUserId());
        mail.setMailType(MailType.WeekCardVip);
        mail.setCate(2);
        mail.setValue1("" + GlobalConf.instance.getWeekCardCheckDay());
        mail.setValue2("" + GlobalConf.instance.getWeekCardCheckDay());
        MailService.instance.createNewMail(mail);
    }
    /* TODO:周卡商店暂不移植，暂无weekcard_shop.xml配置
    public void refreshWeekCardShop(long userId) {
        long now = Time.nowLong();
        WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(userId);
        if (worldUser != null && !Time.isSameWeek(now, worldUser.getRefreshWeekCardShopTime())) {
            UserVip vip = UserVipService.instance.find(userId);
            if (vip != null) {
                if (vip.getWeekCardShopRefreshTime() == 0 || !Time.isSameWeek(now, vip.getWeekCardShopRefreshTime())) {
                    CommonResponse.getUpdate(userId).refreshWeekCardShop = true;
                }
                refreshWeekCardShop(userId, now);
            }
        }
    }

    public void refreshWeekCardShop(long userId, long refreshTime) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserWrite(userId);
        if (worldUser != null) {
            worldUser.setRefreshWeekCardShopTime(refreshTime);
            worldUser.update();
        }
    }
    */
}
