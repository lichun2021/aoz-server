package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CrossLabaActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class CrossLabaActivityManager extends ActivityManager implements ActivityItemInterface {

    public static CrossLabaActivityManager instance;

    public CrossLabaActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<CrossLabaActivityConf> activityList = new CopyOnWriteArrayList<CrossLabaActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.CrossLaba;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        CrossLabaActivityConf conf = new CrossLabaActivityConf(newConf);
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
        return isExist;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        CrossLabaActivityConf removeConf = null;
        for (CrossLabaActivityConf conf : activityList) {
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

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (CrossLabaActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null)
                list.add(item);
        }
        return list;
    }

    protected void sendActivity(CrossLabaActivityConf activity) {

    }

    protected void removeActivity(CrossLabaActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public List<CrossLabaActivityConf> getCurActs() {
        List<CrossLabaActivityConf> list = Lists.newArrayList();
        for (CrossLabaActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                list.add(conf);
        }
        return list;
    }

    public CrossLabaActivityConf getActById(long activityId) {
        for (CrossLabaActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    //    @Override
    //    public ActivityItemState getGidState(int itemGid) {
    //        ActivityItemState state = ActivityItemState.None;
    //        for (CrossLabaActivityConf conf : this.activityList) {
    //            if (conf.getGid() == itemGid) {
    //                if (!conf.isFinished()) {
    //                    state = ActivityItemState.Active;
    //                    break;
    //                } else {
    //                    state = ActivityItemState.ExpiredTime;
    //                }
    //            }
    //        }
    //        return state;
    //    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        boolean expired = false;
        for (CrossLabaActivityConf conf : this.activityList) {
            if (conf.getGid() == itemGid) {
                if (!conf.isFinished()) {
                    return false;
                } else {
                    expired = true;
                }
            }
        }
        return expired;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (!GlobalType.isActivityItem(gid)) {
            return ViewItemExtra.of(GameEnums.ItemViewType.None);
        }
        for (CrossLabaActivityConf conf : this.activityList) {
            if (conf.isOldType()) {
                if (conf.isStarted() && !conf.isFinished() && conf.getGid() == gid) {
                    return ViewItemExtra.of(ItemViewType.Laba, conf.getId(), conf.getBase().getEndTime());
                }
            } else if (conf.isNewType()) {

            }
        }
        return ViewItemExtra.of(ItemViewType.unknownItem);
    }

    //    @Override
    //    public List<Long> getItemInActivity(int gid) {
    //        List<Long> actIds = new ArrayList<Long>();
    //        for (CrossLabaActivityConf conf : this.activityList) {
    //            if (conf.getGid() == gid) {
    //                actIds.add(conf.getId());
    //            }
    //        }
    //        return actIds;
    //    }

}
