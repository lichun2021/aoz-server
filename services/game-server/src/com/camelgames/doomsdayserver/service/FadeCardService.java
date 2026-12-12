package com.camelgames.doomsdayserver.service;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.FadeCardInfo;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.FadeCardConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.UraniumCardConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMonthCard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUraniumCard;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishFadeCardBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class FadeCardService {

    public static FadeCardService instance;

    private GameStorageManager storageManager;

    public FadeCardService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(FadeCardInfo info) {
        this.storageManager.create(info);
    }

    public void update(FadeCardInfo info) {
        this.storageManager.update(info);
    }

    public void delete(FadeCardInfo info) {
        this.storageManager.delete(info);
    }

    public List<FadeCardInfo> getFadeCardInfoList(long userId) {
        return this.storageManager.query(FadeCardInfo.class, userId);
    }

    public FadeCardInfo getFadeCardInfo(long userId, int gid) {
        List<FadeCardInfo> list = this.getFadeCardInfoList(userId);
        List<FadeCardConf> confs = PaymentConfManager.instance.getSameTypeFadeCardConfListByGid(gid);
        Set<Integer> gids = Sets.newHashSet();
        for (FadeCardConf conf : confs) {
            gids.add(conf.getGid());
        }
        for (FadeCardInfo l : list) {
            if (gids.contains(l.getGid())) {
                return l;
            }
        }
        return null;
    }

    public List<Reward> giveFadeCardReward(UserInfo user, int gid) {
        FadeCardInfo info = this.getFadeCardInfo(user.getId(), gid);
        Assertion.isTrue(info != null && !info.hasGiveRewardToday() && info.getLeftDays() > 0, RPCErrorType.ErrorDataError, "user %d weekcard %d error", user.getId(), gid);
        FadeCardConf conf = PaymentConfManager.instance.getFadeCardConfByGid(gid);
        info.setLastRewardTime(Time.nowLong());
        RewardService.getInstance().giveRewards(user, conf.getRewards());
        this.update(info);
        CommonResponse.getUpdate(user.getId()).monthCard = FadeCardService.instance.getAllMonthCards(user);
        return conf.getRewards();
    }

    public List<ViewMonthCard> createFadeCardViews(UserInfo user) {
        List<ViewMonthCard> list = Lists.newArrayList();
        List<FadeCardConf> confs = PaymentConfManager.instance.getFadeCardConfListByChannel(user.getLoginChannel());
        for (FadeCardConf conf : confs) {
            ViewMonthCard view = createFadeCardView(user, conf.getGid());
            if (view != null)
                list.add(view);
        }
        return list;
    }

    public ViewMonthCard createFadeCardView(UserInfo user, int gid) {
        FadeCardConf conf = PaymentConfManager.instance.getFadeCardConfByGid(gid);
        if (conf != null) {
            ViewMonthCard view = new ViewMonthCard();
            FadeCardInfo info = getFadeCardInfo(user.getId(), gid);
            view.setUniqueId(user.getId() * 1000 + conf.getType());
            view.setType(PaymentType.fadeCard.id());
            if (info == null) {
                view.leftDays = 0;
                view.expireTime = 0;
                view.setConf(conf);
            } else {
                List<FadeCardConf> confs = PaymentConfManager.instance.getFadeCardConfListByChannel(user.getLoginChannel());
                FadeCardConf fadecardConf = null;
                for (FadeCardConf temp : confs) {
                    if (temp.getType() == conf.getType()) {
                        fadecardConf = temp;
                        break;
                    }
                }
                view.setConf(fadecardConf);
                view.leftDays = info.getLeftDays();
                view.expireTime = info.getExpireTimeInt();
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
                }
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

    public FadeCardInfo createFadeCardInfo(long userId, int gid) {
        FadeCardInfo info = new FadeCardInfo();
        info.setUserId(userId);
        info.setGid(gid);
        info.setStartTime(0);
        info.setEndTime(0);
        info.setLastRewardTime(Time.nowLong());
        this.create(info);
        return info;
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        List<FadeCardInfo> infos = this.getFadeCardInfoList(user.getId());
        for (FadeCardInfo info : infos) {
            if (info.isTakeEffect()) {
                FadeCardConf conf = PaymentConfManager.instance.getFadeCardConfByGid(info.getGid());
                if (conf != null) {
                    List<Integer> effects = conf.getBuffs();
                    for (int i = 0; i < effects.size(); i += 2) {
                        GameUtility.addAnyValue(map, effects.get(i), effects.get(i + 1));
                    }
                }
            }
        }
        return map;
    }

    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        int count = 0;
        List<FadeCardInfo> infos = this.getFadeCardInfoList(user.getId());
        for (FadeCardInfo info : infos) {
            if (info.isTakeEffect()) {
                FadeCardConf conf = PaymentConfManager.instance.getFadeCardConfByGid(info.getGid());
                count += conf == null ? 0 : conf.getEffectValue(type);
            }
        }
        return count;
    }

    public boolean hasFadeCard(long userId) {
        List<FadeCardInfo> infos = this.getFadeCardInfoList(userId);
        for (FadeCardInfo info : infos) {
            if (info.isTakeEffect()) {
                return true;
            }
        }
        return false;
    }

    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Map> resultMap = dbTool.getList("select user_id,gid,end_time from " + FadeCardInfo.EntryTableName + " where end_time>" + Time.nowLong(), new Object[] {});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            int gid = ((Number) row.get("gid")).intValue();
            long endTime = ((Number) row.get("end_time")).longValue();
            ScheduleEventManager.instance.submit(new FinishFadeCardBuffEvent(userId, gid, endTime));
        }
    }

    public List<Reward> reduceCost(UserInfo user, List<Reward> cost) {
        Map<Integer, TechEffectType> rssType = Maps.newHashMap();
        rssType.put(GlobalType.food.id(), TechEffectType.reduceFoodAmount);
        rssType.put(GlobalType.oil.id(), TechEffectType.reduceOilAmount);
        rssType.put(GlobalType.iron.id(), TechEffectType.reduceIronAmount);
        rssType.put(GlobalType.rareEarth.id(), TechEffectType.reduceRareEarthAmount);
        return ReduceCostBuffManager.instance.reduceCost(user, cost, rssType);
    }

    public List<ViewMonthCard> getAllMonthCards(UserInfo user) {
        List<ViewMonthCard> list = Lists.newArrayList();
        ViewMonthCard m = PaymentService.instance.createMonthCardView(user);
        if (m != null) {
            list.add(m);
        }
        List<FadeCardConf> confs = PaymentConfManager.instance.getFadeCardConfListByChannel(user.getLoginChannel());
        for (FadeCardConf conf : confs) {
            ViewMonthCard view = createFadeCardView(user, conf.getGid());
            if (view != null)
                list.add(view);
        }
        ViewMonthCard vuc = PaymentService.instance.createUraniumCardView(user);
        if (vuc != null) {
            list.add(vuc);
        }
        
        return list;
    }

    public boolean hasBuyMonthCard(long userId) {
        MonthCardInfo info = PaymentService.instance.getMonthCardInfo(userId);
        return info != null && info.getEndTime() > 0;
    }

    public boolean hasBuyFadeCard(long userId) {
        List<FadeCardInfo> fades = this.getFadeCardInfoList(userId);
        for (FadeCardInfo fade : fades) {
            if (fade.getEndTime() > 0) {
                return true;
            }
        }
        return false;
    }

}
