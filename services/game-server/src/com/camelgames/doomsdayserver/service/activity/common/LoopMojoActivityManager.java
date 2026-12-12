package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.LoopMojoActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public abstract class LoopMojoActivityManager extends ActivityManager {

    protected CopyOnWriteArrayList<LoopMojoActivityConf> activityList = new CopyOnWriteArrayList<LoopMojoActivityConf>();

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        LoopMojoActivityConf conf = new LoopMojoActivityConf(newConf);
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
        LoopMojoActivityConf removeConf = null;
        for (LoopMojoActivityConf conf : activityList) {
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
        for (LoopMojoActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.getBase().toExhibitonItem(language);
            if (item != null) {
                item.loopMojoActLevels = conf.getRules().size();
                list.add(item);
            }
        }
        return list;
    }

    protected void removeActivity(LoopMojoActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public List<LoopMojoActivityConf> getCurrentActivityList() {
        List<LoopMojoActivityConf> ret = Lists.newArrayList();
        for (LoopMojoActivityConf conf : activityList) {
            if (conf.isExhibition()) {
                ret.add(conf);
            }
        }
        return ret;
    }

}
