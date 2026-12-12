package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.Npc6ActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.Npc6ActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class Npc6ActivityManager extends ActivityManager {

    public static Npc6ActivityManager instance;

    public Npc6ActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<Npc6ActivityConf> activityList = new CopyOnWriteArrayList<Npc6ActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.Npc6;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        Npc6ActivityConf conf = new Npc6ActivityConf(newConf);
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
        Npc6ActivityConf removeConf = null;
        for (Npc6ActivityConf conf : activityList) {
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
        List<ActivityExhibitionItem> list = new ArrayList<ActivityExhibitionItem>();
        for (Npc6ActivityConf conf : activityList) {
            if (conf.getBase().isViewValid()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(language);
                if (item != null)
                    list.add(item);
            }
        }
        return list;
    }

    protected void sendActivity(Npc6ActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible())
            return;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = activity.getBase().toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
                CommonResponse.getUpdate(userId).npc6MaxTimes = activity.getMaxTimes();
            }
        }
    }

    protected void removeActivity(Npc6ActivityConf removeConf) {
        Npc6ActivityService.instance.finishActivity();
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getBase().getId());
        }
    }

    public Npc6ActivityConf getCurrentActivity() {
        for (Npc6ActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                return conf;
        }
        return null;
    }

    public Npc6ActivityConf getActivityById(long activityId) {
        for (Npc6ActivityConf conf : activityList) {
            if (conf.getId() == activityId)
                return conf;
        }
        return null;
    }

    public List<Reward> visit(long activityId, int gid, int level) {
        Npc6ActivityConf act = null;
        for (Npc6ActivityConf temp : this.activityList) {
            if (temp.getId() == activityId) {
                act = temp;
                break;
            }
        }
        if (act == null) {
            act = getCurrentActivity();
        }
        return act == null ? new ArrayList<Reward>() : act.getRewardByLevel(level);
    }

}
