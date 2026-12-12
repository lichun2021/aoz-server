package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ThirdAnniversaryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ThirdAnniversarySubActConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAnniversaryActivity;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AnniversaryService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryAnnalsActivityService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.HeroLotteryActivityService;
import com.camelgames.doomsdayserver.service.UraniumWishCardActivityService;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.ConnectLineActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.CumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.cumulativelogin.CumulativeLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.item.ExchangeActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.List;

public class ThirdAnniversaryActivityManager extends CommonActivityManager {

    public static ThirdAnniversaryActivityManager instance;
    
    @Override
    public ActivityType getType() {
        return ActivityType.ThirdAnniversary;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new ThirdAnniversaryActivityConf();
    }
    
    public ThirdAnniversaryActivityManager() {
        instance = this;
    }
    
    public ThirdAnniversaryActivityConf getCurrentConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (ThirdAnniversaryActivityConf) conf;
            }
        }
        return null;
    }
    
    public ThirdAnniversaryActivityConf getActivityConf(long activityId) {
        if (activityConfMap.containsKey(activityId)) {
            return (ThirdAnniversaryActivityConf) activityConfMap.get(activityId);
        }
        return null;
    }
    
    public List<ThirdAnniversarySubActConf> fillSubActTitle(ThirdAnniversaryActivityConf conf, GameLanguage lan) {
        List<ThirdAnniversarySubActConf> result = conf.getSubActs();
        for (ThirdAnniversarySubActConf c : result) {
            String textId = String.valueOf(c.getId());
            c.setTitle(conf.getBase().getl10nText(textId, lan));
        }
        return result;
    }
    
    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }
    
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> result = new ArrayList<>();
        ThirdAnniversaryActivityConf currentConf = getCurrentConf();
        if (currentConf != null) {
            ActivityExhibitionItem item = currentConf.toExhibitonItem(userId);
            if (item != null) {
                result.add(item);
            }
        }
        return result;
    }
    
    public List<Long> getActTips(long userId) {
        List<Long> result = new ArrayList<>();
        ThirdAnniversaryActivityConf conf = getCurrentConf();
        if (conf == null) {
            return result;
        }
        int now = Time.nowInt();

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.EcorateChrisTree.id()))) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user != null) {
                List<Long> decorateChrisTreeTips = DecorateChrisTreeActivityManager.instance.getActTips(user);
                if (decorateChrisTreeTips.size() == 2 && decorateChrisTreeTips.get(1) == 1) {
                    result.add(conf.getBase().getId());
                    result.add(1L);
                    return result;
                }
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.CumulativeLogin.id()))) {
            List<Long> ac = CumulativeLoginActivityManager.instance.getActTips(userId); // 累计登录
            if (ac.size() == 2 && ac.get(1) > 0 && conf.isSubActValid(ActivityType.CumulativeLogin.id(), now)) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }
        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.itemExchange.id()))) {
            List<Long> ex = ExchangeActivityManager.instance.getActTips(userId); // 兑换活动
            if (ex.size() == 2 && ex.get(1) > 0 && conf.isSubActValid(ActivityType.itemExchange.id(), now)) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.BattlePass.id()))) {
            List<Long> bp = BattlePassService.instance.getActTips(userId); // bp活动
            if (bp.size() == 2 && bp.get(1) > 0 && conf.isSubActValid(ActivityType.BattlePass.id(), now)) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.BlackFridayCumuLogin.id()))) {
            List<Long> cumuLoginTipsDatas = CumuLoginActivityManager.instance.getActTips(userId);
            if (cumuLoginTipsDatas.size() == 2 && cumuLoginTipsDatas.get(1) > 0) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.BlackFridayMojiHit.id()))) {
            List<Long> bigHitTipsDatas = BigHitActivityManager.instance.getActTips(userId);

            if (bigHitTipsDatas.size() == 2 && bigHitTipsDatas.get(1) > 0) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }


        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.BlackFridayConnect.id()))) {
            List<Long> connectLineTipsDatas = ConnectLineActivityManager.instance.getActTips(userId);
            if (connectLineTipsDatas.size() == 2 && connectLineTipsDatas.get(1) == 1) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.NewLottery.id()))) {
            List<Long> newLotteryTips = NewLotteryActivityManager.instance.getActTips(userId);
            if (newLotteryTips.size() == 2 && newLotteryTips.get(1) == 1) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.FourthAnniversaryBP.id()))) {
            List<Long> tips = FourthAnniversaryBpActivityService.instance.getTips(user);
            if (tips.size() == 2 && tips.get(1) == 1) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.FourthAnniversaryAnnals.id()))) {
            List<Long> tips = FourthAnniversaryAnnalsActivityService.instance.getTips(user);
            if (tips.size() == 2 && tips.get(1) == 1) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.AnniversaryCake.id()))) {
            List<Long> tips = AnniversaryCakeActivityManager.instance.getActTips(user);
            if (tips.size() == 2 && tips.get(1) >= 1) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.Monopoly.id()))) {
            List<Long> tips = MonopolyManager.instance.getActTips(user);
            if (tips.size() == 2 && tips.get(1) >= 1) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.FifthAnniversaryBP.id()))) {
            List<Long> tips = FifthAnniversaryBpActivityManager.instance.getTips(user);
            if (tips.size() == 2 && tips.get(1) >= 1) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.UraniumWishCard.id()))) {
            List<Long> tips = UraniumWishCardActivityService.instance.getTips(user);
            if (tips.size() == 2 && tips.get(1) >= 1) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.HeroLottery.id()))) {
            List<Long> tips = HeroLotteryActivityService.instance.getTips2(user);
            if (tips.size() == 2 && tips.get(1) >= 1) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        if (conf.getActTypeSet().contains(Long.valueOf(ActivityType.FifthAnniversaryGiveFlower.id()))) {
            List<Long> tips = FifthAnniversaryGiveFlowerActivityManager.instance.getTips(user);
            if (tips.size() == 2 && tips.get(1) >= 1) {
                result.add(conf.getBase().getId());
                result.add(1L);
                return result;
            }
        }

        return result;
    }
    
    public boolean isPopWindow(UserInfo user) {
        ThirdAnniversaryActivityConf conf = getCurrentConf();
        if (conf == null || conf.getPopTimes() <= 0) {
            return false;
        }
        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.getId());
        UserAnniversaryActivity entry = AnniversaryService.instance.findOrCreateUserAnniversaryActivity(user.getId(), conf.getBase().getId());
        if (wu.getCityLevel() <= GlobalConf.instance.getTransferServerLevelLimit()) {
            return false;
        }
        long now = Time.nowLong();
        if (Time.isSameDay(now, entry.getLastPopTime()) && entry.getPopCount() >= conf.getPopTimes()) {
            return false;
        }
        {
            entry.setPopCount(entry.getPopCount() + 1);
            entry.setLastPopTime(now);
            AnniversaryService.instance.update(entry);
            return true;
        }
    }
}
