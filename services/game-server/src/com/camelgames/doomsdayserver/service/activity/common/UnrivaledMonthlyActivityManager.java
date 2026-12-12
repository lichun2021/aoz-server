package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.newminigame.UnrivaledMonthlyActivityService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class UnrivaledMonthlyActivityManager extends ActivityManager implements ActivityItemInterface {

    public static UnrivaledMonthlyActivityManager instance;

    public UnrivaledMonthlyActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<UnrivaledMonthlyActivityConf> activityList = new CopyOnWriteArrayList<UnrivaledMonthlyActivityConf>();

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.UnrivaledMonthly;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        UnrivaledMonthlyActivityConf conf = new UnrivaledMonthlyActivityConf(newConf);
        boolean isExists = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getId() == newConf.getId()) {
                activityList.set(i, conf);
                isExists = true;
                break;
            }
        }
        if (!isExists) {
            activityList.add(conf);
        }
        sendActivity(conf);
        return isExists;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        UnrivaledMonthlyActivityConf removeConf = null;
        for (UnrivaledMonthlyActivityConf conf : activityList) {
            if (conf.getId() == activityConfId) {
                removeConf = conf;
                activityList.remove(removeConf);
                removeActivity(removeConf);
                break;
            }
        }
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        return addActivityConf(newConf);
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    protected void sendActivity(UnrivaledMonthlyActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible())
            return;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser worldUser = WorldUserManager.getInstance().get(userId);
            if (worldUser.getCityLevel() >= activity.getJoinLevel()) {
                ActivityExhibitionItem item = activity.getBase().toExhibitonItem(worldUser.getLanguage());
                if (item != null) {
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    CommonResponse.addCreateView(userId, item);
                    CommonResponse.getUpdate(userId).viewUnrivaledMonthlyPayment = PaymentService.instance.createUnrivaledMonthlyPaymentView(user);
                }
            }
        }
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        UnrivaledMonthlyActivityConf conf = getCurViewAct();
        if (conf != null) {
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            if (cityLevel >= conf.getJoinLevel()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
                if (item != null) {
                    list.add(item);
                }
            }
        }
        return list;
    }

    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        UnrivaledMonthlyActivityConf conf = getCurAct();
        if (conf != null) {
            if (UnrivaledMonthlyActivityService.instance.canReward(user.getId(), conf) > 0) {
                tips.add(conf.getId());
                tips.add((long)GameEnums.TipShape.box.id());
            }
        }
        return tips;
    }

    protected void removeActivity(UnrivaledMonthlyActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }
    
    public UnrivaledMonthlyActivityConf getCurAct() {
        return this.activityList.stream()
                .filter(act -> act.getBase().isValid())
                .findFirst().orElse(null);
    }

    public UnrivaledMonthlyActivityConf getCurViewAct() {
        return this.activityList.stream()
                .filter(act -> act.getBase().isViewValid())
                .findFirst().orElse(null);
    }

    public UnrivaledMonthlyActivityConf getActById(long actId) {
        for (UnrivaledMonthlyActivityConf act : this.activityList) {
            if (act.getId() == actId) {
                return act;
            }
        }
        return null;
    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        if (itemGid != GlobalType.itemUnrialedMonthlyCoin.id()) {
            return false;
        }
        UnrivaledMonthlyActivityConf conf = getCurAct();
        return conf == null;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (gid != GlobalType.itemUnrialedMonthlyCoin.getId()) {
            return ViewItemExtra.of(GameEnums.ItemViewType.unknownItem);
        }
        UnrivaledMonthlyActivityConf conf = getCurAct();
        if (conf == null) {
            return ViewItemExtra.of(GameEnums.ItemViewType.UnrivaledMonthly);
        }
        return ViewItemExtra.of(GameEnums.ItemViewType.UnrivaledMonthly, conf.getId(), conf.getBase().getEndTime());
    }
}
