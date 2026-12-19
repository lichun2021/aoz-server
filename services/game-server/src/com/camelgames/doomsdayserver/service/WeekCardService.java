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
        ViewWeekCard claimAllView = createClaimAllWeekCardView(user);
        if (claimAllView != null) {
            list.add(claimAllView);
        }
        return list;
    }

    public ViewWeekCard createClaimAllWeekCardView(UserInfo user) {
        if (user == null) {
            return null;
        }
        ViewWeekCard view = new ViewWeekCard();
        String channel = user.getLoginChannel() != null ? user.getLoginChannel() : "camel_google";
        view.setVirtualClaimAll(
                com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.CLAIM_ALL_WEEKCARD_GID,
                com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.CLAIM_ALL_WEEKCARD_TYPE,
                "com.camelgames.aoz.claimallweekcard",
                channel,
                56000);
        // Determine whether all 5 resource/speed week cards are already active
        int minLeftDays = Integer.MAX_VALUE;
        int activeCoreCount = 0;
        List<WeekCardConf> confs = PaymentConfManager.instance.getWeekCardConfListByChannel(channel);
        if (confs != null) {
            for (WeekCardConf conf : confs) {
                if (conf.getType() >= WeekCardConfType.food.id() && conf.getType() <= WeekCardConfType.speed.id()) {
                    WeekCardInfo info = this.getWeekCardInfo(user.getId(), conf.getGid());
                    int ld = (info != null) ? info.getLeftDays() : 0;
                    if (ld > 0) {
                        activeCoreCount++;
                        if (ld < minLeftDays) minLeftDays = ld;
                    }
                }
            }
        }
        view.leftDays = (activeCoreCount >= 5 && minLeftDays < Integer.MAX_VALUE) ? minLeftDays : 0;
        view.rewardTimeLeft = 0;
        view.endTimes = 0;
        float usdPrice = 14.99f;
        view.setPrice(user.isRMBClient() ? 98.0f : usdPrice);
        int tokenCoin = 0;
        try {
            tokenCoin = AOZCoinPayService.getAOZCoinFromUsd(usdPrice);
        } catch (Throwable ignored) {
        }
        view.setAOZCoinPrice(Math.max(1499, tokenCoin));
        List<Reward> ext = Lists.newArrayList();
        ext.add(new Reward(com.camelgames.doomsdayserver.configs.GlobalType.freeMojo, 4000));
        ext.add(new Reward(com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.ITEM_COMMON_SPEED, 1, 5));
        view.addExtRewards(ext);
        view.addRewards(ext);
        return view;
    }

    /**
     * Activate or extend all 5 core resource/speed week cards (food 25, wood 26, stone 27, iron 28, speed 29)
     * for 7 days on ClaimAllWeekCard (PaymentType 110) purchase.
     */
    public List<Reward> activateAllWeekCards(UserInfo user) {
        List<Reward> totalExt = Lists.newArrayList();
        if (user == null) {
            return totalExt;
        }
        String channel = user.getLoginChannel() != null ? user.getLoginChannel() : "camel_google";
        List<WeekCardConf> confs = PaymentConfManager.instance.getWeekCardConfListByChannel(channel);
        if (confs == null || confs.isEmpty()) {
            confs = PaymentConfManager.instance.getWeekCardConfListByChannel("camel_google");
        }
        Set<Integer> activatedTypes = Sets.newHashSet();
        long maxEndTime = Time.nowLong() + Time.Week;
        if (confs != null) {
            for (WeekCardConf conf : confs) {
                int ty = conf.getType();
                if (ty < WeekCardConfType.food.id() || ty > WeekCardConfType.speed.id()) {
                    continue;
                }
                if (activatedTypes.contains(ty)) {
                    continue;
                }
                activatedTypes.add(ty);
                WeekCardInfo info = this.getWeekCardInfo(user.getId(), conf.getGid());
                if (info == null) {
                    info = this.createWeekCardInfo(user.getId(), conf.getGid());
                }
                if (info.getLeftDays() > 0) {
                    info.setEndTime(info.getEndTime() + Time.Week);
                } else {
                    info.setStartTime(Time.nowLong());
                    info.setEndTime(info.getStartTime() + Time.Week);
                    info.setLastRewardTime(0);
                }
                this.update(info);
                if (info.getEndTime() > maxEndTime) {
                    maxEndTime = info.getEndTime();
                }
                try {
                    if (CommonResponse.get(user.getId()) != null) {
                        ViewWeekCard vw = this.createWeekCardView(user, conf.getGid());
                        if (vw != null) {
                            CommonResponse.getUpdate(user.getId()).add(vw);
                        }
                    }
                } catch (Throwable ignored) {
                }
                if (conf.getExtraRewards() != null) {
                    totalExt.addAll(conf.getExtraRewards());
                }
            }
        }
        try {
            if (CommonResponse.get(user.getId()) != null) {
                ViewWeekCard claimAllView = this.createClaimAllWeekCardView(user);
                if (claimAllView != null) {
                    CommonResponse.getUpdate(user.getId()).add(claimAllView);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            UserVipService.instance.changeWeekCardVipXp(user.getId(),
                    com.camelgames.doomsdayserver.configs.GlobalConf.instance.getWeekCardVipWeekScore() * Math.max(1, activatedTypes.size()),
                    maxEndTime);
        } catch (Throwable ignored) {
        }
        if (totalExt.isEmpty()) {
            totalExt.add(new Reward(com.camelgames.doomsdayserver.configs.GlobalType.freeMojo, 4000));
        }
        totalExt.add(new Reward(com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.ITEM_COMMON_SPEED, 1, 5));
        return RewardUtil.combine(totalExt);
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
