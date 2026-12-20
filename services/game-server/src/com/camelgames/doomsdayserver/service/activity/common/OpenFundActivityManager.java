package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenFundActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenFundActivityConf.OpenFundActivityRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenFundActivity;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ClearOpenActEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OpenFundActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

/**
 * 成长基金活动跟用户相关
 */
public class OpenFundActivityManager extends ActivityManager {

    public static OpenFundActivityManager instance;

    public OpenFundActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<OpenFundActivityConf> activityList = new CopyOnWriteArrayList<OpenFundActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.OpenFund;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        OpenFundActivityConf conf = new OpenFundActivityConf(newConf);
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
        OpenFundActivityConf removeConf = null;
        for (OpenFundActivityConf conf : activityList) {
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
        OpenFundActivityConf currentAct = OpenFundActivityManager.instance.getActById(activityId);
        if (currentAct == null) {
            LoggerService.debug("OpenFundActivityConf is null, uid:{}, actId:{}", userId, activityId);
            return 0;
        }
        UserOpenFundActivity fund = OpenFundActivityService.instance.findFund(userId);
        if (fund == null) {
            LoggerService.debug("user fund is null, uid:{}, actId:{}", userId, activityId);
            return currentAct.getRulesList().size();
        }
        int remainNum = currentAct.getRulesList().size() - fund.getLevels().size();
        return remainNum > 0 ? remainNum : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }
    public OpenFundActivityConf getCurrConf() {
        for (OpenFundActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return conf;
            }
        }
        return null;
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    protected void removeActivity(OpenFundActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public OpenFundActivityConf getActByCreateTime(int createTime) {
        for (OpenFundActivityConf act : activityList) {
            if (act.isStarted() && createTime * Time.Second <= Time.nowLong() && Time.nowLong() <= createTime * Time.Second + 7 * Time.Day) {
                return act;
            }
        }
        return null;
    }

    public OpenFundActivityConf getActById(long id) {
        for (OpenFundActivityConf act : activityList) {
            if (act.getId() == id) {
                return act;
            }
        }
        return null;
    }

    public ActivityExhibitionItem getCurrentActItem(UserInfo user) {
        UserOpenFundActivity fund = OpenFundActivityService.instance.findFund(user.getId());
        if (fund == null){
            OpenFundActivityService.instance.processLogin(user);
            fund = OpenFundActivityService.instance.findFund(user.getId());
        }
        if (fund == null){
            //LoggerService.debug("XXXXXY fund is null:{}-{}", user.getId(), user.getName());
            return null;
        }
        OpenFundActivityConf act = this.getActById(fund.getActivityId());
        if (act == null) {
            //LoggerService.debug("XXXXXY OpenFundActivityConf is null:{}-{}-fundId:{}", user.getId(), user.getName(), fund.getActivityId());
            return null;
        }

        boolean finish = true;
        for (OpenFundActivityRewardConf conf : act.getRulesList()) {
            if (fund.getLevels().contains(conf.getLevel()))
                continue;
            finish = false;
        }
        if (finish) {
            //LoggerService.debug("XXXXXY fund is FINISH:{}-{}-fundId:{}, lvls:{}", user.getId(), user.getName(), fund.getActivityId(), fund.getLevels());

            return null;
        }

        ActivityExhibitionItem item = act.toExhibitonItem(user.getLanguage());
        if (fund.getGid() > 0) {
            item.hideFundEndTime = 1;
            item.endTime = (int) ((Time.nowLong() + Time.Week * 20) / Time.Second);
        } else {
            int endTime = (int) ((fund.getEnterTime() + act.getFinishHour() * Time.Hour) / Time.Second);
            if (Time.nowInt() >= endTime) {
                //LoggerService.debug("XXXXXY fund is OUT OF DATE:{}-{}-fundId:{}, fund.getEnterTime():{}, act.getFinishHour():{}, fundEndTime:{}, now:{}",
                        //user.getId(), user.getName(), fund.getActivityId(), fund.getEnterTime(),act.getFinishHour(), endTime, Time.nowInt());

                return null;
            }
            item.endTime = (int) ((fund.getEnterTime() + act.getFinishHour() * Time.Hour) / Time.Second);
        }

        //LoggerService.debug("XXXXXY fund is ADD ACT_EX ITEM:{}-{}-fundId:{}, fund.getEnterTime():{}, act.getFinishHour():{}, now:{}",
                //user.getId(), user.getName(), fund.getActivityId(), fund.getEnterTime(),act.getFinishHour(), Time.nowInt());

        ScheduleEventManager.instance.submit(new ClearOpenActEvent(user.getId(), fund.getActivityId(), item.endTime * Time.Second));
        return item;
    }

}
