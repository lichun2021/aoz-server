package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleTime;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.tools.Time;
import java.util.ArrayList;
import java.util.List;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.OpeningCatalog;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;


public class SuperCycleActivityManager extends ActivityManager {

    public static SuperCycleActivityManager instance;

    public SuperCycleActivityManager() {
        instance = this;
    }

    private List<SuperCycleActivityConf> currentList() {
        OpeningCatalog current = ActivityConfManager.catalog();
        return current == null ? activityList : current.cycles();
    }

    protected CopyOnWriteArrayList<SuperCycleActivityConf> activityList = new CopyOnWriteArrayList<SuperCycleActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.SuperCycle;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        SuperCycleActivityConf conf = new SuperCycleActivityConf(newConf);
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
        SuperCycleActivityConf removeConf = null;
        for (SuperCycleActivityConf conf : activityList) {
            if (conf.getId() == activityConfId) {
                removeConf = conf;
                activityList.remove(removeConf);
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

    protected void sendActivity(SuperCycleActivityConf activity) {

    }

    public List<ActivityExhibitionItem> getActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        SuperCycleService service=SuperCycleService.instance;
        SuperCycleWar current=service.getCurrentWar(), next=service.getNextWar();
        ActivityExhibitionItem item=null;
        if (current==null && next==null) {
            SuperCycleWar previous=service.getPreWeekWar();
            long start=Time.mondayOfCurrentWeek(Time.nowLong());
            long end=start+SystemConfigService.instance.getSuperCycleFinishViewDay()*Time.Day;
            if (previous!=null && previous.periodConfig()!=null && Time.nowLong()<end)
                item=previous.periodConfig().toExhibitionItemEndView(userId,previous,start,end);
        } else {
            SuperCycleActivityConf conf=displayConfig(current,next);
            if (conf!=null) item=conf.toExhibitonItem(userId,current,next);
        }
        if (item!=null) retList.add(item);
        return retList;
    }

    /** Choose the single enabled mapping covering the entire selected week. Text and rewards come from that war. */
    public SuperCycleActivityConf displayConfig(SuperCycleWar current,SuperCycleWar next) {
        SuperCycleWar war=current!=null?current:next;
        SuperCycleTime clock=SuperCycleService.instance.getCycleTime();
        if (war==null || war.periodConfig()==null || clock==null || clock.getNextTime()<=0) return null;
        if (current!=null && (war.getCurType()==null || war.getCurStageInterval()==null)) return null;
        long start=war.getWeekStartTime();
        if (current==null && clock.getNextTime()!=start) return null;
        SuperCycleActivityConf match=null;
        for (SuperCycleActivityConf candidate:currentList()) {
            ActivityBaseConf base=candidate.getBase();
            if (!base.isEnable() || !base.isVisible()
                    || base.getStatus()!=com.camelgames.doomsdayserver.GameEnums.ActivityStatus.Valid
                    || base.getBeginTime()*Time.Second>start || base.getEndTime()*Time.Second<start+Time.Week) continue;
            if (match!=null) return null;
            match=candidate;
        }
        return match!=null && match.getId()==war.periodConfig().getId() ? war.periodConfig() : null;
    }

    public SuperCycleActivityConf getCurAct() {
        SuperCycleActivityConf active = null;
        for (SuperCycleActivityConf conf : currentList()) {
            if (conf.getBase().isEnable() && conf.getBase().isVisible()
                    && conf.getBase().getStatus() == com.camelgames.doomsdayserver.GameEnums.ActivityStatus.Valid
                    && conf.isStarted() && com.camelgames.tools.Time.nowInt() < conf.getBase().getEndTime()) {
                if (active != null) return null;
                active = conf;
            }
        }
        return active;
    }

    public void syncAct(long userId) {
        List<ActivityExhibitionItem> list = getActivityExhibitionItems(userId);
        for (ActivityExhibitionItem l : list) {
            CommonResponse.addUpdateView(userId, l);
        }
    }

}
