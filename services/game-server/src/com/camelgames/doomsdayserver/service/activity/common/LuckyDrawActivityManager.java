package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.LuckyDrawActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LuckyDrawActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class LuckyDrawActivityManager extends ActivityManager implements ActivityItemInterface {

    public static LuckyDrawActivityManager instance;

    public LuckyDrawActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<LuckyDrawActivityConf> activityList = new CopyOnWriteArrayList<LuckyDrawActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.luckyDraw;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        LuckyDrawActivityConf conf = new LuckyDrawActivityConf(newConf);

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
        LuckyDrawActivityService.instance.checkActivityConf(conf);
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        LuckyDrawActivityConf removeConf = null;
        for (LuckyDrawActivityConf conf : activityList) {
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

    public List<ActivityExhibitionItem> getActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (LuckyDrawActivityConf conf : activityList) {
            if (conf.getBase().isViewValid() && conf.getBase().isVisible()) {
                ActivityExhibitionItem item = conf.toExhibitonItem(user);
                if (item != null) {
                    retList.add(item);
                }
            }
        }
        return retList;
    }

    protected void sendActivity(LuckyDrawActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible()) {
            return;
        }

        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            ActivityExhibitionItem item = activity.toExhibitonItem(user);
            if (item != null) {
                CommonResponse.addUpdateView(userId, item);
            }
        }
    }

    public LuckyDrawActivityConf getCurrentActivity() {
        for (LuckyDrawActivityConf conf : activityList) {
            if (conf.isValid())
                return conf;
        }
        return null;
    }

    public LuckyDrawActivityConf getCurrentViewValidActivity() {
        for (LuckyDrawActivityConf conf : activityList) {
            if (conf.getBase().isViewValid())
                return conf;
        }
        return null;
    }

    protected void removeActivity(LuckyDrawActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public boolean isExpiredTime(int itemGid) {
        boolean needExpire = false;
        for (LuckyDrawActivityConf conf : this.activityList) {
            if (conf.isCostItem(itemGid)) {
                if (!conf.isFinished()) { //只要有一个活跃活动有这个道具就不过期
                    return false;
                } else {
                    needExpire = true;
                }
            }
        }

        return needExpire;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        LuckyDrawActivityConf curConf = getCurrentActivity();
        if(curConf != null && curConf.isCostItem(gid)){
            return ViewItemExtra.of(ItemViewType.LuckyDrawActivity,curConf.getId(),curConf.getBase().getEndTime());
        }
        for (LuckyDrawActivityConf conf : this.activityList) {
            if (conf.isCostItem(gid)) {
                return ViewItemExtra.of(ItemViewType.LuckyDrawActivity);
            }
        }
        return ViewItemExtra.of(ItemViewType.unknownItem);
    }

    public LuckyDrawActivityConf getActivity(long activityId) {
        for (LuckyDrawActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    public void checkNewCityLevel(UserInfo user, int cityLevel) {
        LuckyDrawActivityConf conf = this.getCurrentActivity();
        if (conf != null && cityLevel == conf.getOpenCityLevel()) {
            ActivityExhibitionItem item = conf.toExhibitonItem(user);
            if (item != null) {
                CommonResponse.addUpdateView(user.getId(), item);
            }
        }
    }
}
