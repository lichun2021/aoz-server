package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserVip;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WeekCardVipConf;
import com.camelgames.doomsdayserver.configs.WeekCardVipConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWeekCardVip;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWeekCardVipLvl;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.RefreshWeekCardDailyRewardTimeEvent;
import com.camelgames.tools.Time;

public class WeekCardVipService {

    public static WeekCardVipService instance = new WeekCardVipService();

    public void processLogin(UserInfo user) {
        UserVip vip = UserVipService.instance.find(user.getId());
        /* TODO:周卡商店暂不移植，暂无weekcard_shop.xml配置
        if (!vip.isWeekCardXpRatio()) {
            vip.setWeekCardXp(vip.getWeekCardXp() * GlobalConf.instance.getWeekCardXpRatio());
            vip.setWeekCardXpRatio(true);
            UserVipService.instance.update(vip);
        }
        */
        if (vip.getWeekCardDailyNextRewardTime() == 0) {
            refreshWeekCardDailyNextRewardTime(user.getId());
        }
    }

    public void changeWeekCardVipXp(long userId, int increaseXp) {
        if (increaseXp == 0) {
            return;
        }
        UserVip vip = UserVipService.instance.find(userId);
        if (vip == null) {
            return;
        }
        int oldWeekCardXp = vip.getWeekCardXp();
        vip.setWeekCardXp(vip.getWeekCardXp() + increaseXp);
        UserVipService.instance.update(vip);
        if (vip.getWeekCardDailyNextRewardTime() == 0) {
            this.refreshWeekCardDailyNextRewardTime(userId);
        }
        updateWeekCardVip(userId);
        addWeekCardVipXpLog(userId, oldWeekCardXp, vip.getWeekCardXp());
    }

    public void addWeekCardVipXpLog(long userId, int oldXp, int newXp) {
        try {
            RewardLog log = new RewardLog(0, oldXp, newXp);
            log.setLogName("week_card_vip_xp");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add weekcardxp log error");
        }
    }

    public void refreshWeekCardDailyNextRewardTime(long userId) {
        int weekCardVipLvl = this.getWeekCardVipLevel(userId);
        WeekCardVipConf conf = ConfigManager.getInstance().getWeekCardVipConfMap().get(weekCardVipLvl);
        if (conf == null) {
            return;
        }
        long now = Time.nowLong();
        long startOfDay = Time.startOfDay(now) / Time.Second * Time.Second;
        long nextTime = startOfDay + Time.Day;
        UserVip vip = UserVipService.instance.find(userId);
        if (vip.getWeekCardDailyNextRewardTime() == 0) {
            vip.setWeekCardDailyNextRewardTime(startOfDay);
        } else {
            vip.setWeekCardDailyNextRewardTime(nextTime);
        }
        UserVipService.instance.update(vip);
        RefreshWeekCardDailyRewardTimeEvent.submitEvent(userId, nextTime);
    }

    public ViewWeekCardVip createWeekCardVipView(long userId) {
        UserVip vip = UserVipService.instance.find(userId);
        if (vip != null) {
            int weekCardVipLvl = this.getWeekCardVipLevel(userId);
            ViewWeekCardVip view = new ViewWeekCardVip();
            view.level = weekCardVipLvl;
            view.xp = Math.min(vip.getWeekCardXp(), WeekCardVipConfManager.maxXp());
            for (WeekCardVipConf conf : ConfigManager.getInstance().getWeekCardVipConfMap().values()) {
                ViewWeekCardVipLvl viewLvl = new ViewWeekCardVipLvl();
                viewLvl.lvl = conf.getLevel();
                viewLvl.score = conf.getXp();
                viewLvl.rewards.addAll(conf.getDailyRewards());
                view.levels.add(viewLvl);
            }
            view.timeLeft = -1;
            if (vip.getWeekCardDailyNextRewardTime() > 0) {
                WeekCardVipConf conf = ConfigManager.getInstance().getWeekCardVipConfMap().get(weekCardVipLvl);
                if (conf != null  && conf.getDailyRewards().size() > 0) {
                    if (Time.nowLong() >= vip.getWeekCardDailyNextRewardTime()) {
                        view.timeLeft = 0;
                    } else {
                        view.timeLeft = (int) ((vip.getWeekCardDailyNextRewardTime() - Time.nowLong()) / Time.Second);
                    }
                }
            }
            return view;
        }
        return null;
    }

    public int getWeekCardVipLevel(long userId) {
        int lvl = 0;
        UserVip vip = UserVipService.instance.find(userId);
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

    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Map> resultMap = dbTool.getList("select user_id, weekcard_daily_next_reward_time from " + UserVip.EntryTableName + " where weekcard_daily_next_reward_time>" + Time.nowLong(),
                new Object[] {});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            long finishTime = ((Number) row.get("weekcard_daily_next_reward_time")).longValue();
            RefreshWeekCardDailyRewardTimeEvent.submitEvent(userId, finishTime);
        }
    }

    public void updateWeekCardVip(long userId) {
        ViewWeekCardVip view = createWeekCardVipView(userId);
        if (view != null) {
            CommonResponse.getUpdate(userId).weekCardVip = view;
        }
    }

}
