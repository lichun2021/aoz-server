package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.UpdateVersionActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.schedule.CheckUpdateVersionActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class UpdateVersionActivityManager extends CommonActivityManager {

    public static UpdateVersionActivityManager instance;
    
    public UpdateVersionActivityManager() {
        instance = this;
    }
    
    @Override
    public ActivityType getType() {
        return ActivityType.UpdateVersion;
    }
    
    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new UpdateVersionActivityConf();
    }
    
    public UpdateVersionActivityConf getCurrentActConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (UpdateVersionActivityConf) conf;
            }
        }
        return null;
    }
    
    /**
     * 从活动开始到活动结束的6小时
     * 
     * @return
     */
    public UpdateVersionActivityConf getCurrentActConfForMail() {
        for (CommonActivityConf conf : activityList) {
            if (Time.nowInt() >= conf.getBase().getBeginTime()
                && Time.nowInt() <= (conf.getBase().getEndTime() * 1000L + 6 * Time.Hour) / 1000L) {
                return (UpdateVersionActivityConf) conf;
            }
        }
        return null;
    }
    
    public UpdateVersionActivityConf getActConfById(long actId) {
        return (UpdateVersionActivityConf) activityConfMap.get(actId);
    }
    
//    @Override
//    public int getActivityLeftProcess(long userId, long activityId) {
//        return super.getActivityLeftProcess(userId, activityId);
//    }
    
    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (CommonActivityConf conf : activityList) {
            UpdateVersionActivityConf actConf = (UpdateVersionActivityConf) conf;
            if (conf.timeIsInActivity(Time.nowInt()) && conf.getBase().isVisible() && actConf.isViewValid(user.getId())) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(user.getLanguage());
                if (item != null) {
                    retList.add(item);
                }
            }
        }
        return retList;
    }
    
//    @Override
//    protected void onAddOrUpdateConf(CommonActivityConf conf) {
//        
//    }
    
    @Override
    public void checkStatus() {
        super.checkStatus();
        // 补发奖励
        for (CommonActivityConf conf : activityList) {
            checkRewardMail(conf);
        }
    }
    
    // 活动结束后的6小时内，每一小时检查一下补发情况，避免停服导致发奖失败
    public void checkRewardMail(CommonActivityConf conf) {
        if (conf.getBase().getType() != ActivityType.UpdateVersion) {
            return;
        }
        long endTime = conf.getBase().getEndTime() * 1000L;
        long maxTime = conf.getBase().getEndTime() * 1000L + 6 * Time.Hour;
        long now = Time.nowLong();
        if (!(now > endTime && now <= maxTime)) {
            return;
        }
        // 活动结束后1分钟补发奖励
        if ((now / Time.Minute - 1) % 60 != 0) {
            return;
        }
        ScheduleEventManager.instance.submit(new CheckUpdateVersionActivityEvent(conf.getBase().getId()));
    }
}
