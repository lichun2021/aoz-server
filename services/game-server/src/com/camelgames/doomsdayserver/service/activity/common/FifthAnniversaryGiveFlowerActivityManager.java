package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryGiveFlowerActivity;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerDBToolManager;
import com.camelgames.doomsdayserver.giveflower.schedule.GiveFlowerSyncChatEvent;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryGiveFlowerService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Set;

public class FifthAnniversaryGiveFlowerActivityManager extends CommonActivityManager implements ActivityItemInterface {

    public static FifthAnniversaryGiveFlowerActivityManager instance;

    public FifthAnniversaryGiveFlowerActivityManager() {
        instance = this;
    }

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.FifthAnniversaryGiveFlower;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new FifthAnniversaryGiveFlowerConf();
    }

    public FifthAnniversaryGiveFlowerConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (FifthAnniversaryGiveFlowerConf) conf;
            }
        }
        return null;
    }

    public FifthAnniversaryGiveFlowerConf getCurrentViewActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isViewValid()) {
                return (FifthAnniversaryGiveFlowerConf) conf;
            }
        }
        return null;
    }

    public FifthAnniversaryGiveFlowerConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (FifthAnniversaryGiveFlowerConf) act;
            }
        }
        return null;
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return Lists.newArrayList();
    }

    @Override
    protected void syncCreateActivityExhibition(CommonActivityConf conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        FifthAnniversaryGiveFlowerConf giveFlowerConf = (FifthAnniversaryGiveFlowerConf)conf;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            ActivityExhibitionItem item = giveFlowerConf.toExhibitonItem(userId);
            if (item != null) {
                item.giveFlowerChatCost = giveFlowerConf.getChatCost();
                item.chatTrigger = giveFlowerConf.getChatTrigger();
                item.showIcon = giveFlowerConf.getIconTrigger();
                item.effectTrigger = giveFlowerConf.getEffectTrigger();
                item.bigmapTrigger = giveFlowerConf.getBigmapTrigger();
                item.giveFlowerShareGlobal = giveFlowerConf.getShareGlobal();
                item.giveFlowerShareActivity = giveFlowerConf.getShareActivity();
                CommonResponse.addCreateView(userId, item);
                UserInfo user = AccountService.instance.getUserInfo(userId);
                CommonResponse.getUpdate(userId).viewFifthAnniversaryGiveFlowerPayment = PaymentService.instance.createFifthAnniversaryPaymentView(user);
            }
        }
        syncChat(conf);
        LoggerService.debug("update give flower activity conf.");
    }

    @Override
    protected void syncUpdateActivityExhibition(CommonActivityConf conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        FifthAnniversaryGiveFlowerConf giveFlowerConf = (FifthAnniversaryGiveFlowerConf)conf;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            ActivityExhibitionItem item = giveFlowerConf.toExhibitonItem(userId);
            if (item != null) {
                item.giveFlowerChatCost = giveFlowerConf.getChatCost();
                item.chatTrigger = giveFlowerConf.getChatTrigger();
                item.showIcon = giveFlowerConf.getIconTrigger();
                item.effectTrigger = giveFlowerConf.getEffectTrigger();
                item.bigmapTrigger = giveFlowerConf.getBigmapTrigger();
                item.giveFlowerShareGlobal = giveFlowerConf.getShareGlobal();
                item.giveFlowerShareActivity = giveFlowerConf.getShareActivity();
                CommonResponse.addUpdateView(userId, item);
                UserInfo user = AccountService.instance.getUserInfo(userId);
                CommonResponse.getUpdate(userId).viewFifthAnniversaryGiveFlowerPayment = PaymentService.instance.createFifthAnniversaryPaymentView(user);
            }
        }
        syncChat(conf);
        LoggerService.debug("update give flower activity conf.");
    }

    public void syncChat(CommonActivityConf conf) {
        FifthAnniversaryGiveFlowerConf giveFlowerConf = (FifthAnniversaryGiveFlowerConf)conf;
        if (giveFlowerConf.getBase().getBeginTime() > Time.nowInt()) {
            GiveFlowerSyncChatEvent.submitEvent(giveFlowerConf.id(), giveFlowerConf.getGroupId(), giveFlowerConf.getBase().getBeginTime() * Time.Second - Time.nowLong(), false);
        } else if (giveFlowerConf.getBase().getEndTime() < Time.nowInt()) {
            GiveFlowerSyncChatEvent.submitEvent(giveFlowerConf.id(), giveFlowerConf.getGroupId(), 0, true);
        }
        LoggerService.debug("load giveflower activity. id: " + giveFlowerConf.id() + " beginTime: " + giveFlowerConf.getBase().getBeginTime() + " endTime: " + giveFlowerConf.getBase().getEndTime());
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItem(UserInfo user) {
        List<ActivityExhibitionItem> retList = Lists.newArrayList();
        FifthAnniversaryGiveFlowerConf conf = getCurrentViewActConf();
        if (conf != null && conf.getBase().isVisible()) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            if (cityLevel >= conf.getNeedCityLevel()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
                if (item != null) {
                    item.giveFlowerChatCost = conf.getChatCost();
                    item.chatTrigger = conf.getChatTrigger();
                    item.showIcon = conf.getIconTrigger();
                    item.effectTrigger = conf.getEffectTrigger();
                    item.bigmapTrigger = conf.getBigmapTrigger();
                    item.giveFlowerShareGlobal = conf.getShareGlobal();
                    item.giveFlowerShareActivity = conf.getShareActivity();
                    retList.add(item);
                }
            }
        }
        return retList;
    }

    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        FifthAnniversaryGiveFlowerConf conf = getCurrentActConf();
        if (conf != null) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            if (cityLevel >= conf.getNeedCityLevel()) {
                if (FifthAnniversaryGiveFlowerService.getInstance().canReward(user.getId(), conf) || FifthAnniversaryGiveFlowerService.getInstance().canCharmReward(user.getId(), conf)) {
                    tips.add(conf.id());
                    tips.add((long)GameEnums.TipShape.box.id());
                } else if (GiveFlowerDBToolManager.instance.haveNewNotice(conf.id(), user.getId())) {
                    tips.add(conf.id());
                    tips.add((long)GameEnums.TipShape.excPoint.id());
                }
            }
        }
        return tips;
    }

    public List<Long> getNewTips(long userId) {
        List<Long> ret = Lists.newArrayList();
        FifthAnniversaryGiveFlowerConf conf = getCurrentActConf();
        if (conf != null && conf.isShowNewTip()) {
            UserFifthAnniversaryGiveFlowerActivity userAct = FifthAnniversaryGiveFlowerService.instance.getUserFifthAnniversaryGiveFlowerActivity(userId, conf.id());
            Set<Integer> subSet = GameUtility.computeSetSubtraction(conf.getNewTipsSet(), userAct.getFinishNewTips());
            Set<Integer> charmSubSet = GameUtility.computeSetSubtraction(conf.getCharmNewTipsSet(), userAct.getFinishCharmNewTips());
            if (!subSet.isEmpty() || !charmSubSet.isEmpty()) {
                ret.add(conf.id());
                ret.add(1L);
            }
        }
        return ret;
    }

    public List<Long> getNewNoticeTips() {
        List<Long> tips = Lists.newArrayList();
        FifthAnniversaryGiveFlowerConf conf = getCurrentActConf();
        if (conf != null) {
            tips.add(conf.id());
            tips.add((long)GameEnums.TipShape.excPoint.id());
        }
        return tips;
    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        if (itemGid != GlobalType.fifthAnniversaryFlower.id() && itemGid != GlobalType.fifthAnniversaryLove.id()) {
            return false;
        }
        FifthAnniversaryGiveFlowerConf conf = getCurrentActConf();
        if (conf == null) {
            return true;
        } else {
            return Time.nowInt() >= conf.getBase().getEndTime();
        }
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (gid != GlobalType.fifthAnniversaryFlower.id() && gid != GlobalType.fifthAnniversaryLove.id()) {
            return ViewItemExtra.of(GameEnums.ItemViewType.unknownItem);
        }
        FifthAnniversaryGiveFlowerConf conf = getCurrentActConf();
        if (conf == null) {
            return ViewItemExtra.of(GameEnums.ItemViewType.GiveFlower);
        } else {
            return ViewItemExtra.of(GameEnums.ItemViewType.GiveFlower, conf.id(), conf.getBase().getEndTime());
        }
    }
}
