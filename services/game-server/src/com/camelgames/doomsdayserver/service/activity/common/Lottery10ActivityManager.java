package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.Lottery10ActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserLottery10Activity;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Lottery10Service;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class Lottery10ActivityManager extends ActivityManager implements ActivityItemInterface {

    public static Lottery10ActivityManager instance;

    public Lottery10ActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<Lottery10ActivityConf> activityList = new CopyOnWriteArrayList<Lottery10ActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.Lottery10;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        Lottery10ActivityConf conf = new Lottery10ActivityConf(newConf);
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
        Lottery10ActivityConf removeConf = null;
        for (Lottery10ActivityConf conf : activityList) {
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

        Lottery10ActivityConf conf = getActById(activityId);
        if (conf == null) {
            LoggerService.debug("Lottery10ActivityConf is null, uid:{}, actId:{}", userId, activityId);
            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }
        UserLottery10Activity info = Lottery10Service.instance.findInfo(userId, conf.getId());
        if (info == null) {
            LoggerService.debug("UserLottery10Activity is null:uid:{}, actId:{}", userId, activityId);
            return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
        }
        int remainNum = conf.getGoldmaxLottery() - info.getLotteryNum();
        return remainNum > 0 ? remainNum : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (Lottery10ActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(language);
            if (item != null)
                list.add(item);
        }
        return list;
    }

    protected void sendActivity(Lottery10ActivityConf activity) {

    }

    protected void removeActivity(Lottery10ActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public List<Lottery10ActivityConf> getCurActs() {
        List<Lottery10ActivityConf> list = Lists.newArrayList();
        for (Lottery10ActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished()) {
                list.add(conf);
            }
        }
        return list;
    }

    public Lottery10ActivityConf getActById(long activityId) {
        for (Lottery10ActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

//    public ActivityItemState getGidState(int itemGid) {
//        ActivityItemState state = ActivityItemState.None;
//        for (Lottery10ActivityConf conf : activityList) {
//            if (itemGid == conf.getLotteryItem().getId()) {
//                if (!conf.isFinished()) {
//                    return ActivityItemState.Active;
//                } else {
//                    state = ActivityItemState.ExpiredTime;
//                }
//            }
//        }
//        return state;
//    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (!GlobalType.isActivityItem(gid)) {
            return ViewItemExtra.of(GameEnums.ItemViewType.None);
        }
        for (Lottery10ActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished() && gid == conf.getLotteryItem().getId()) {
                return ViewItemExtra.of(ItemViewType.Lottery10,conf.getId(),conf.getBase().getEndTime());
            }
        }
        return ViewItemExtra.of(ItemViewType.unknownItem);
    }

    public List<Long> getItemInActivity(int gid) {
        List<Long> actIds = new ArrayList<Long>();
        for (Lottery10ActivityConf conf : activityList) {
            if (gid == conf.getLotteryItem().getId()) {
                actIds.add(conf.getId());
            }
        }
        return actIds;
    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        boolean needExpire = false;
        for (Lottery10ActivityConf conf : this.activityList) {
            if(itemGid == conf.getLotteryItem().getId()){
                if (!conf.isFinished()) {
                    return false;
                } else {
                    needExpire = true;
                }
            }
           
        }

        return needExpire;
    }

}
