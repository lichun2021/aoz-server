package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalIndependentActivityConf;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalHospitalService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.world.WorldUserManager;


public class SuperCarnivalIndependentActivityManager extends ActivityManager {

    public static SuperCarnivalIndependentActivityManager instance;

    public SuperCarnivalIndependentActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<SuperCarnivalIndependentActivityConf> activityList = new CopyOnWriteArrayList<SuperCarnivalIndependentActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.SuperCarnivalIndependent;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        SuperCarnivalIndependentActivityConf conf = new SuperCarnivalIndependentActivityConf(newConf);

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
        SuperCarnivalIndependentActivityConf removeConf = null;
        for (SuperCarnivalIndependentActivityConf conf : activityList) {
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

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = new ArrayList<ActivityExhibitionItem>();
        SuperCarnivalIndependentActivityConf curAct = this.getCurAct();
        if (curAct != null) {
            ActivityExhibitionItem item = createExhibitionItem(curAct, userId);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }
    
    private ActivityExhibitionItem createExhibitionItem(SuperCarnivalIndependentActivityConf conf, long userId) {
        ActivityExhibitionItem item = conf.toExhibitonItem(userId);
        if (item != null) {
            SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
            if (war != null && war.isIndependent()) {
                SuperCarnivalWarHospital hospital = SuperCarnivalHospitalService.instance.findHospital(war.getId(), userId);
                if (hospital != null && hospital.needHint()) {
                    item.actHint = 1;
                }
            }
        }
        return item;
    }

    protected void sendActivity(SuperCarnivalIndependentActivityConf activity) {

    }

    public SuperCarnivalIndependentActivityConf getCurAct() {
        for (SuperCarnivalIndependentActivityConf conf : activityList) {
            return conf;
        }
        return null;
    }

    public void updateAct() {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            List<ActivityExhibitionItem> items = getValidActivityExhibitionItems(userId);
            for (ActivityExhibitionItem item : items) {
                CommonResponse.addUpdateView(userId, item);
            }
        }
    }

    public void sendActivity(SuperCarnivalIndependentActivityConf conf, long userId) {
        ActivityExhibitionItem item = createExhibitionItem(conf, userId);
        if (item != null) {
            CommonResponse.addUpdateView(userId, item);
        }
    }
    
}
