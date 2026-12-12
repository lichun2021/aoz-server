package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.TurntableActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.TurntableActivityConf.ItemTurntable;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.TurntableActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishTurntableActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Lists;

//这个活动来自wao,在aoz从来没有使用过，活动道具处理存在缺陷
@Deprecated
public class TurntableActivityManager extends ActivityManager implements ActivityItemInterface {

    public static TurntableActivityManager instance;

    public TurntableActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<TurntableActivityConf> activityList = new CopyOnWriteArrayList<TurntableActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.turntable;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        TurntableActivityConf conf = new TurntableActivityConf(newConf);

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
        TurntableActivityConf removeConf = null;
        for (TurntableActivityConf conf : activityList) {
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
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    protected void sendActivity(TurntableActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible()) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            LoggerService.debug("update item turntable activity user:" + userId);
            CommonResponse.addUpdateView(userId, activity.toMessage(user));
        }
    }

    protected void removeActivity(TurntableActivityConf conf) {
        ScheduleEventManager.instance.submit(new FinishTurntableActivityEvent(conf.getId(), conf.getNeedMap()));
    }

    public List<TurntableActivityMessage> getClientValidActivitys(UserInfo user) {
        List<TurntableActivityMessage> list = Lists.newArrayList();
        for (TurntableActivityConf conf : this.activityList) {
            try {
                if (conf.getBase().isValid() && conf.isValid() && conf.getBase().isVisible()) {
                    TurntableActivityMessage message = conf.toMessage(user);
                    if (message != null) {
                        list.add(message);
                    } else {
                        LoggerService.error("get item turntable activity cof message is null,id=" + conf.getId() + " name=" + conf.getBase().getName());
                    }
                }
            } catch (Exception e) {
                LoggerService.error("get item turntable activity cof message error,id=" + conf.getId() + " name=" + conf.getBase().getName(), e);
            }
        }
        return list;
    }

    protected TurntableActivityConf getConf(int activityId) {
        for (TurntableActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    public List<Reward> lottery(UserInfo user, int activityId, int poolId, int times) {
        TurntableActivityConf conf = getConf(activityId);
        Assertion.isTrue(conf != null && !conf.isFinished(), RPCErrorType.ErrorDataError, "turntable activity : [%d] activity is finished", activityId);

        Reward cost = conf.getNeedMap().get(poolId);

        Reward totalCost = new Reward(cost.getId(), cost.getLevel(), cost.getCount() * times);

        ItemInfo itemInfo = ItemService.instance.getItem(user.getId(), totalCost.getId(), totalCost.getLevel());
        if (itemInfo == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorItemNotExists);
        }
        Assertion.isTrue(itemInfo.getCount() > 0 && itemInfo.getCount() >= totalCost.getCount(), RPCErrorType.ErrorDataError, "Item :[%d, %d, %d]  num not enough %d", itemInfo.getGid(), itemInfo
                .getLevel(), itemInfo.getCount(), totalCost.getCount());

        RewardService.getInstance().pay(user, totalCost);

        ItemTurntable turntable = conf.getRewardMap().get(poolId);

        List<Reward> list = Lists.newArrayList();
        for (int time = 1; time <= times; time++) {
            list.add(turntable.random());
        }
        RewardService.getInstance().giveRewards(user, list);

        return list;
    }

    public GameEnums.ItemViewType getTurntableItemType(int gid) {
        if (!GlobalType.isActivityItem(gid)) {
            return GameEnums.ItemViewType.None;
        }
        for (TurntableActivityConf conf : activityList) {
            if (conf.isTurntableItem(gid)) {
                return ItemViewType.turntable;
            }
        }
        return ItemViewType.unknownItem;
    }

    public boolean isExpiredTime(int itemGid) {
        for (TurntableActivityConf conf : activityList) {
            if (conf.isFinished()) {
                for (Reward need : conf.getNeedMap().values()) {
                    if (itemGid == need.getId())
                        return true;
                }
            }
        }

        return false;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        for (TurntableActivityConf conf : activityList) {
            for (Reward need : conf.getNeedMap().values()) {
                if (gid == need.getId())
                    return ViewItemExtra.of(ItemViewType.turntable);
            }
        }
        return ViewItemExtra.of(ItemViewType.unknownItem);
    }

}
