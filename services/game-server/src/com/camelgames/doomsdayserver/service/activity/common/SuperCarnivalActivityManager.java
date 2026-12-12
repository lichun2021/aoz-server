package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalHospitalService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.world.WorldUserManager;


public class SuperCarnivalActivityManager extends ActivityManager {

    public static SuperCarnivalActivityManager instance;

    public SuperCarnivalActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<SuperCarnivalActivityConf> activityList = new CopyOnWriteArrayList<SuperCarnivalActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.SuperCarnival;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        SuperCarnivalActivityConf conf = new SuperCarnivalActivityConf(newConf);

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
        SuperCarnivalActivityConf removeConf = null;
        for (SuperCarnivalActivityConf conf : activityList) {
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
        SuperCarnivalActivityConf curAct = this.getCurAct();
        if (curAct != null) {
            ActivityExhibitionItem item = createExhibitionItem(curAct, userId);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }
    
    private ActivityExhibitionItem createExhibitionItem(SuperCarnivalActivityConf conf, long userId) {
        ActivityExhibitionItem item = conf.toExhibitonItem(userId);
        if (item != null) {
            SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
            if (war != null && !war.isIndependent()) {
                SuperCarnivalWarHospital hospital = SuperCarnivalHospitalService.instance.findHospital(war.getId(), userId);
                if (hospital != null && hospital.needHint()) {
                    item.actHint = 1;
                }
            }
        }
        return item;
    }

    protected void sendActivity(SuperCarnivalActivityConf activity) {

    }

    public SuperCarnivalActivityConf getCurAct() {
        for (SuperCarnivalActivityConf conf : activityList) {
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

    public void sendActivity(SuperCarnivalActivityConf conf, long userId) {
        ActivityExhibitionItem item = createExhibitionItem(conf, userId);
        if (item != null) {
            CommonResponse.addUpdateView(userId, item);
        }
    }
    
}
