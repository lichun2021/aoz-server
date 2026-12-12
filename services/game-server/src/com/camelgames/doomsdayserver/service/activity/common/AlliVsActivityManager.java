package com.camelgames.doomsdayserver.service.activity.common;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.AlliRaceWarStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.AlliVsActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public final class AlliVsActivityManager extends ActivityManager {

    public static AlliVsActivityManager instance;

    public AlliVsActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<AlliVsActivityConf> activityList = new CopyOnWriteArrayList<AlliVsActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.AllianceRace;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        AlliVsActivityConf conf = new AlliVsActivityConf(newConf);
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
        AlliVsActivityConf removeConf = null;
        for (AlliVsActivityConf conf : activityList) {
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
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (AlliVsActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(language);
            if (item != null)
                list.add(item);
        }
        return list;
    }

    protected void sendActivity(AlliVsActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible())
            return;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = activity.toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }
    }

    protected void removeActivity(AlliVsActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public AlliVsActivityConf getAct(long activityId) {
        for (AlliVsActivityConf act : this.activityList) {
            if (act.getId() == activityId)
                return act;
        }
        return null;
    }

    public void syncAct(long activityId, AlliRaceWarStatus status) {
        AlliVsActivityConf act = null;
        for (AlliVsActivityConf conf : this.activityList) {
            if (conf.getId() == activityId) {
                act = conf;
                break;
            }
        }

        if (act != null) {
            if (status == AlliRaceWarStatus.Cancel) {
                removeActivity(act);
            } else {
                sendActivity(act);
            }
        }
    }

}
