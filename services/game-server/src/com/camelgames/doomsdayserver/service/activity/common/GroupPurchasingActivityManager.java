package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingDataManager;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingUserScore;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class GroupPurchasingActivityManager extends CommonActivityManager implements ActivityItemInterface {
    
    public static GroupPurchasingActivityManager instance;
    
    public GroupPurchasingActivityManager() {
        instance = this;
    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        if (itemGid != GlobalType.groupPurchasingTicket.id()) {
            return false;
        }
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        return act == null;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (gid != GlobalType.groupPurchasingTicket.id()) {
            return ViewItemExtra.of(ItemViewType.unknownItem);
        }
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        if (act == null) {
            return ViewItemExtra.of(ItemViewType.GroupPurchasing);
        } else {
            return ViewItemExtra.of(ItemViewType.GroupPurchasing, act.getActId(), (int) (act.getEndTime() / 1000));
        }
    }

    @Override
    public ActivityType getType() {
        return ActivityType.GroupPurchasing;
    }

    public GroupPurchasingActivityConf getCurrentActivityConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (GroupPurchasingActivityConf) conf;
            }
        }
        return null;
    }
    
    public GroupPurchasingActivityConf getActivityConf(long activityId) {
        if (!activityConfMap.containsKey(activityId)) {
            return null;
        }
        return (GroupPurchasingActivityConf) activityConfMap.get(activityId);
    }
    
    public GroupPurchasingActivityConf getActById(long actId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == actId) {
                return (GroupPurchasingActivityConf) act;
            }
        }
        return null;
    }
    
    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new GroupPurchasingActivityConf();
    }
    
    @Override
    public void checkStatus() {
        super.checkStatus();
    }
    
    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }
    
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = new ArrayList<>();
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        if (act != null) {
            GroupPurchasingActivityConf conf = act.getActConf();
            if (conf != null) {
                ActivityExhibitionItem item = conf.toExhibitonItem(userId);
                if (item != null) {
                    list.add(item);
                }
            }
        }
        return list;
    }
    
    public void paySucess(ViewPaymentResult paymentResult) {
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        if (act == null || !act.isInFixPrice()) {
            return;
        }
        GroupPurchasingActivityConf conf = act.getActConf();
        if (conf == null) {
            return;
        }
        
        long userId = paymentResult.userId;
        int score = paymentResult.mojo / conf.getExchangeRate();
        GroupPurchasingService.instance.recordScore(act.getActId(), userId, score);
    }
    
    public List<Long> getActTips(UserInfo user) {
        List<Long> list = Lists.newArrayList();
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        if (act == null) {
            return list;
        }
        GroupPurchasingActivityConf conf = act.getActConf();
        if (conf == null) {
            return list;
        }
        long count = GroupPurchasingService.instance.getPersonalRewardCount(conf, user.getId());
        count += ItemService.instance.getItemCount(user.getId(), GlobalType.groupPurchasingTicket.id(), 0);
        if (count > 0) {
            list.add(act.getActId());
            list.add(count);
        }
        return list;
    }

    public List<Long> getNewTips(long userId) {
        List<Long> ret = Lists.newArrayList();
        GroupPurchasingActivityConf conf = getCurrentActivityConf();
        if (conf != null) {
            GroupPurchasingUserScore userScore = GroupPurchasingService.instance.getOrCreateUserScore(conf.id(), userId);
            if (userScore != null) {
                Set<Integer> subSet = Sets.newHashSet();
                if (conf.isShowNewTip()) {
                    subSet.addAll(GameUtility.computeSetSubtraction(conf.getNewTipsSet(), userScore.getFinishNewTips()));
                }
                GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
                if (act != null && Time.nowLong() < act.getPurchasingTime()) {
                    subSet.addAll(GameUtility.computeSetSubtraction(conf.getNewAllianceItem(), userScore.getAllianceNewTips()));
                    subSet.addAll(GameUtility.computeSetSubtraction(conf.getNewServerItem(), userScore.getServerNewTips()));
                }
                if (!subSet.isEmpty()) {
                    ret.add(conf.id());
                    ret.add((long)subSet.size());
                }
            }
        }
        return ret;
    }
}
