package com.camelgames.doomsdayserver.service.activity.common;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulatePaymentItemConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulatePaymentItemActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AccumulatePaymentItemActivityManager extends ActivityManager {

    public static AccumulatePaymentItemActivityManager instance;

    public AccumulatePaymentItemActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<AccumulatePaymentItemConf> activityList = new CopyOnWriteArrayList<AccumulatePaymentItemConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.accumulatePaymentItem;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        AccumulatePaymentItemConf conf = new AccumulatePaymentItemConf(newConf);

        boolean isExist = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getId() == newConf.getId()) {
                activityList.set(i, conf);
                isExist = true;
                break;
            }
        }
        if (!isExist) {
            activityList.add(conf);
        }
        sendActivity(conf);
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        AccumulatePaymentItemConf removeConf = null;
        for (AccumulatePaymentItemConf conf : activityList) {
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
    public int getActivityLeftProcess(long userId, long activityId) {
        AccumulatePaymentItemConf conf = AccumulatePaymentItemActivityManager.instance.getActivity(activityId);
        if (conf == null) {
            LoggerService.debug("AccumulatePaymentItemConf is null, id :{}", activityId);
            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }
        UserAccumulatePaymentItemActivity userAccumulate = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentItemActivity.class,
                userId, conf.getId());
        if (userAccumulate == null) {
            LoggerService.debug("UserAccumulatePaymentItemActivity is null, uid:{}, actId:{}", userId, activityId);
            return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
        }

        if (userAccumulate.getTotalTakeReward() == userAccumulate.getTotalReward()) {
            return GameEnums.ActivityLeftProcessValue.NoLeft.id();
        }

        return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> items = Lists.newArrayList();
        for (AccumulatePaymentItemConf conf : activityList) {
            if (conf.getBase().isViewValid()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(language);
                if (item != null) {
                    items.add(item);
                }
            }
        }
        return items;
    }
    
    protected void sendActivity(AccumulatePaymentItemConf activity) {
        if (activity.getBase().isViewValid()) {
            List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : allUser) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                CommonResponse.addUpdateView(userId, activity.getBase().toExhibitonItem(user.getLanguage()));
            }
        }
    }

    public AccumulatePaymentItemConf getCurrentActivity() {
        for (AccumulatePaymentItemConf conf : activityList) {
            if (conf.getBase().isValid())
                return conf;
        }
        return null;
    }

    protected void removeActivity(AccumulatePaymentItemConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public AccumulatePaymentItemConf getActivity(long activityId) {
        for (AccumulatePaymentItemConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    public void paySuccess(ViewPaymentResult paymentResult) {
        try {
            AccumulatePaymentItemConf actConf = this.getCurrentActivity();
            if (actConf == null) {
                return;
            }
            // 防止支付延迟 给120秒的容错
            int actEndTime = actConf.getBase().getEndTime() + 2 * 60;
            if (Time.nowInt() > actEndTime) {
                return;
            }

            long userId = paymentResult.userId;
            long activityId = actConf.getBase().getId();

            UserAccumulatePaymentItemActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentItemActivity.class,
                    userId, activityId);
            if (accumulateAct == null) {
                accumulateAct = new UserAccumulatePaymentItemActivity();
                accumulateAct.setActivityId(activityId);
                accumulateAct.setEnterTime(Time.nowLong());
                accumulateAct.setUserId(userId);
                ActivityService.instance.createUserActivity(accumulateAct);
            }

            accumulateAct.addMojo(paymentResult.mojo);
            accumulateAct.setTotalReward(accumulateAct.getTotalMojo() / actConf.getProportion());
            LoggerService.debug("accumulate payment item activity, add mojo!user={} activityid={} addmojo={} totalmojo={}", userId, activityId,
                    paymentResult.mojo, accumulateAct.getTotalMojo());
            if (accumulateAct.getTotalTakeReward() < accumulateAct.getTotalReward()) {
                CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
            }
            ActivityService.instance.update(accumulateAct);
        } catch (Exception e) {
            LoggerService.error("accumulate payment item activity process error!payment gid=" + paymentResult.gid + ", user=" + paymentResult.userId + ", mojo="
                    + paymentResult.mojo, e);
        }
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        AccumulatePaymentItemConf conf = this.getCurrentActivity();
        if (conf != null) {
            UserAccumulatePaymentItemActivity accumulateAct = ActivityService.instance.getUserActivityByActivityId(UserAccumulatePaymentItemActivity.class,
                    userId, conf.getBase().getId());
            if (accumulateAct != null) {
                for (int index = 0; index < conf.getRewardSize(); index++) {
                    int canTakeRewardItemCount = conf.getCanTakeRewardItemCount(index, accumulateAct.getTotalReward(), accumulateAct.getTotalTakeReward(),
                            accumulateAct.getTakeReward(index));
                    if (canTakeRewardItemCount > 0) {
                        list.add(conf.getBase().getId());
                        list.add(new Long(1));
                        break;
                    }
                }
            }
        }
        return list;
    }
}
