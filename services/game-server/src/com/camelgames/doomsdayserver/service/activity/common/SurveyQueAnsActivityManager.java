package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurveyQueAnsActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class SurveyQueAnsActivityManager extends ActivityManager {

    public static SurveyQueAnsActivityManager instance;

    public SurveyQueAnsActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<SurveyQueAnsActivityConf> activityList = new CopyOnWriteArrayList<SurveyQueAnsActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.SurveyQueAns;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        SurveyQueAnsActivityConf conf = new SurveyQueAnsActivityConf(newConf);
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
        SurveyQueAnsActivityConf removeConf = null;
        for (SurveyQueAnsActivityConf conf : activityList) {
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

    protected void removeActivity(SurveyQueAnsActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public List<SurveyQueAnsActivityConf> getCurAct() {
        List<SurveyQueAnsActivityConf> list = Lists.newArrayList();
        for (SurveyQueAnsActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                list.add(conf);
        }
        return list;
    }

    public SurveyQueAnsActivityConf getActById(long activityId) {
        for (SurveyQueAnsActivityConf conf : activityList) {
            if (conf.getId() == activityId)
                return conf;
        }
        return null;
    }

    public List<ActivityExhibitionItem> getActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (SurveyQueAnsActivityConf conf : getCurAct()) {
            ActivityExhibitionItem item = conf.toExhibitonItem(user);
            if (item != null && item.surveyHasAnswerd != 1) {
                list.add(item);
            }
        }
        return list;
    }

    public void updateAct(UserInfo user) {
        List<ActivityExhibitionItem> list = this.getActivityExhibitionItems(user);
        for (ActivityExhibitionItem item : list) {
            CommonResponse.addUpdateView(user.getId(), item);
        }
    }

}
