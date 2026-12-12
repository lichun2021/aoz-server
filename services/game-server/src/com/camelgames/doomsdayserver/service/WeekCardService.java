package com.camelgames.doomsdayserver.service;

import java.util.Calendar;
import java.util.List;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.WeekCardConfType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.WeekCardInfo;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.WeekCardConf;
import com.camelgames.doomsdayserver.configs.WeekCardVipConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWeekCard;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class WeekCardService {

    public static WeekCardService instance;

    private GameStorageManager storageManager;

    public WeekCardService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(WeekCardInfo info) {
        this.storageManager.create(info);
    }

    public void update(WeekCardInfo info) {
        this.storageManager.update(info);
    }

    public void delete(WeekCardInfo info) {
        this.storageManager.delete(info);
    }

    public List<WeekCardInfo> getWeekCardInfoList(long userId) {
        return this.storageManager.query(WeekCardInfo.class, userId);
    }

    public WeekCardInfo getWeekCardInfo(long userId, int gid) {
        List<WeekCardInfo> list = this.getWeekCardInfoList(userId);
        List<WeekCardConf> confs = PaymentConfManager.instance.getSameTypeWeekCardConfListByGid(gid);
        Set<Integer> gids = Sets.newHashSet();
        for (WeekCardConf conf : confs) {
            gids.add(conf.getGid());
        }
        for (WeekCardInfo l : list) {
            if (gids.contains(l.getGid())) {
                return l;
            }
        }
        return null;
    }

    public List<Reward> giveWeekCardReward(UserInfo user, int gid) {
        WeekCardInfo info = this.getWeekCardInfo(user.getId(), gid);
        Assertion.isTrue(info != null && !info.hasGiveRewardToday() && info.getLeftDays() > 0, RPCErrorType.ErrorDataError, "user %d weekcard %d error", user.getId(), gid);
        WeekCardConf conf = PaymentConfManager.instance.getWeekCardConfByGid(gid);
        List<Reward> weekcardVipRewards = WeekCardVipConfManager.getWeekCardVipReward(user.getId(), conf);
        List<Reward> ret = RewardUtil.combine(conf.getRewards(), weekcardVipRewards);
        RewardService.getInstance().giveRewards(user, ret);
        info.setLastRewardTime(Time.nowLong());
        this.update(info);
        CommonResponse.getUpdate(user.getId()).add(createWeekCardView(user, gid));
        return ret;
    }

    public List<ViewWeekCard> createWeekCardViews(UserInfo user) {
        List<ViewWeekCard> list = Lists.newArrayList();
        List<WeekCardConf> confs = PaymentConfManager.instance.getWeekCardConfListByChannel(user.getLoginChannel());
        for (WeekCardConf conf : confs) {
            ViewWeekCard view = createWeekCardView(user, conf.getGid());
            if (view != null)
                list.add(view);
        }
        return list;
    }

    public ViewWeekCard createWeekCardView(UserInfo user, int gid) {
        WeekCardConf conf = PaymentConfManager.instance.getWeekCardConfByGid(gid);
        if (conf != null && conf.getCityLevel() <= CityService.instance.getCityLevel(user.getId()) && ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second + conf.getOpenTime()
                * Time.Day <= Time.nowLong()) {
            ViewWeekCard view = new ViewWeekCard();
            WeekCardInfo info = WeekCardService.instance.getWeekCardInfo(user.getId(), gid);
            if (info == null) {
                view.leftDays = 0;
                view.setConf(conf);
                view.addRewards(conf.getRewards());
                view.addExtRewards(conf.getExtraRewards());
                view.addVipRewards(WeekCardVipConfManager.getWeekCardVipRewardList(conf));
            } else {
                List<WeekCardConf> confs = PaymentConfManager.instance.getWeekCardConfListByChannel(user.getLoginChannel());
                WeekCardConf weekcardConf = null;
                for (WeekCardConf temp : confs) {
                    if (temp.getType() == conf.getType()) {
                        weekcardConf = temp;
                        break;
                    }
                }
                view.setConf(weekcardConf);
                view.leftDays = info.getLeftDays();
                view.endTimes = (int)(info.getEndTime()/1000);
                if (info.getLeftDays() > 0) {
                    if (info.hasGiveRewardToday()) {
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTimeInMillis(Time.nowLong());
                        calendar.add(Calendar.HOUR, 24);
                        calendar.set(Calendar.HOUR, 0);
                        calendar.set(Calendar.MINUTE, 0);
                        calendar.set(Calendar.SECOND, 0);
                        calendar.set(Calendar.MILLISECOND, 0);
                        view.rewardTimeLeft = (int) (calendar.getTimeInMillis() - Time.nowLong()) / 1000;
                    } else {
                        view.rewardTimeLeft = 0;
                    }
                } else {
                    view.addExtRewards(weekcardConf.getExtraRewards());
                }
                view.addRewards(weekcardConf.getRewards());
                view.addVipRewards(WeekCardVipConfManager.getWeekCardVipRewardList(weekcardConf));
            }
            if (user.isRMBClient()) {
                view.setPrice(conf.getRmbPrice());
            } else {
                view.setPrice(conf.getPrice());
            }
            view.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(conf.getPrice()));
            return view;
        }
        return null;
    }

    public WeekCardInfo createWeekCardInfo(long userId, int gid) {
        WeekCardInfo info = new WeekCardInfo();
        info.setUserId(userId);
        info.setGid(gid);
        info.setStartTime(0);
        info.setEndTime(0);
        info.setLastRewardTime(Time.nowLong());
        this.create(info);
        return info;
    }

    public WeekCardInfo getAutoKMWeekCard(long userId) {
        List<WeekCardInfo> infoList = this.getWeekCardInfoList(userId);
        if(infoList!=null){
            for(WeekCardInfo info:infoList) {
                WeekCardConf conf = PaymentConfManager.instance.getWeekCardConfByGid(info.getGid());
                if(conf.getType() == WeekCardConfType.autoKM.id()) {
                   return info;
                }
            }
        }
        return null;
    }
}
