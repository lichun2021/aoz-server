package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenWishActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenWishActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ClearOpenActEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.OpenWishActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

/**
 * 开服许愿池活动跟用户相关
 */
public class OpenWishActivityManager extends ActivityManager {

    public static OpenWishActivityManager instance;

    public OpenWishActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<OpenWishActivityConf> activityList = new CopyOnWriteArrayList<OpenWishActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.OpenWish;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        OpenWishActivityConf conf = new OpenWishActivityConf(newConf);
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
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        OpenWishActivityConf removeConf = null;
        for (OpenWishActivityConf conf : activityList) {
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

    protected void removeActivity(OpenWishActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public OpenWishActivityConf getActByCreateTime(int createTime) {
        for (OpenWishActivityConf act : activityList) {
            if (Time.nowLong() - ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second >= (act.getFinishHour() + act.getBeginHour() + 24) * Time.Hour)
                continue;
            if (act.isStarted() && ActivityConfManager.instance.getServerLoopOpenTime() <= createTime && createTime <= ActivityConfManager.instance.getServerLoopOpenTime() + act.getBeginHour()
                    * 3600) {
                return act;
            }
        }
        return null;
    }

    public OpenWishActivityConf getActById(long id) {
        for (OpenWishActivityConf act : activityList) {
            if (act.getId() == id) {
                return act;
            }
        }
        return null;
    }

    public ActivityExhibitionItem getCurrentActItem(UserInfo user) {
        List<UserOpenWishActivity> wishes = OpenWishActivityService.instance.findWishs(user.getId());
        if (wishes.size() == 0)
            return null;

        boolean finish = true;
        for (UserOpenWishActivity wish : wishes) {
            if (wish.isFinish())
                continue;
            finish = false;
        }
        if (finish)
            return null;

        UserOpenWishActivity wish = wishes.get(0);
        OpenWishActivityConf act = this.getActById(wish.getActivityId());
        if (act == null)
            return null;

        int endTime = (int) ((wish.getEnterTime() + act.getFinishHour() * Time.Hour) / Time.Second);
        if (Time.nowInt() >= endTime)
            return null;
        ActivityExhibitionItem item = act.toExhibitonItem(user.getLanguage());
        item.endTime = endTime;
        ScheduleEventManager.instance.submit(new ClearOpenActEvent(user.getId(), wish.getActivityId(), endTime * Time.Second));
        return item;
    }

}
