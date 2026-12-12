package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenServerActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenServerActivityFlag;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.OpenServerActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

/**
 * 开服活动跟用户相关
 */
public class OpenServerActivityManager extends ActivityManager {

    public static OpenServerActivityManager instance;

    public OpenServerActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<OpenServerActivityConf> activityList = new CopyOnWriteArrayList<OpenServerActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.OpenServer;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        OpenServerActivityConf conf = new OpenServerActivityConf(newConf);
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
        OpenServerActivityConf removeConf = null;
        for (OpenServerActivityConf conf : activityList) {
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

    protected void removeActivity(OpenServerActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public ActivityExhibitionItem getCurrentActItem(UserInfo user) {
        OpenServerActivityConf act = OpenServerActivityService.instance.getCurrentValidAct(user.getId());
        if (act == null)
            return null;
        ActivityExhibitionItem item = act.toExhibitonItem(user.getLanguage());
        if (item == null)
            return null;
        UserOpenServerActivityFlag flag = OpenServerActivityService.instance.findFlag(user.getId(), act.getId());
        if (flag == null)
            return null;
        item.endTime = (int) ((flag.getEnterTime() + act.getFinishHour() * Time.Hour) / Time.Second);
        return item;
    }

    public OpenServerActivityConf getActByCreateTime(int createTime) {
        for (OpenServerActivityConf act : activityList) {
            if (Time.nowLong() - ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second >= (act.getFinishHour() + act.getBeginHour() + 24) * Time.Hour)
                continue;
            if (act.isStarted() && ActivityConfManager.instance.getServerLoopOpenTime() <= createTime
                    && createTime <= ActivityConfManager.instance.getServerLoopOpenTime() + act.getBeginHour() * 3600L)
                return act;
        }
        return null;
    }

    public OpenServerActivityConf getActById(long activityId) {
        for (OpenServerActivityConf act : activityList) {
            if (act.getId() == activityId) {
                return act;
            }
        }
        return null;
    }

}
