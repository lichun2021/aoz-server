package com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserActCollectionData;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser.ActCollectionActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser.ActCollectionSubActConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.CommonActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ActCollectionActivityManager extends CommonActivityManager {

    public static ActCollectionActivityManager instance;

    @Override
    public ActivityType getType() {
        return ActivityType.ActCollectionForNewUser;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new ActCollectionActivityConf();
    }

    public ActCollectionActivityManager() {
        instance = this;
    }

    public ActCollectionActivityConf getCurrentConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (ActCollectionActivityConf) conf;
            }
        }
        return null;
    }

    public ActCollectionActivityConf getActivityConf(long activityId) {
        if (activityConfMap.containsKey(activityId)) {
            return (ActCollectionActivityConf) activityConfMap.get(activityId);
        }
        return null;
    }

    public List<ActCollectionSubActConf> fillSubActTitle(ActCollectionActivityConf conf, GameLanguage lan) {
        Collection<ActCollectionSubActConf> result = conf.getSubActTypeConfMap().values();
        for (ActCollectionSubActConf c : result) {
            String textId = String.valueOf(c.getId());
            c.setTitle(conf.getBase().getl10nText(textId, lan));
        }
        return (List<ActCollectionSubActConf>) result;
    }


    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {

        ActCollectionActivityConf currentConf = getCurrentConf();
        if (currentConf == null) {
            return null;
        }

        List<ActivityExhibitionItem> actExs = Lists.newArrayList();
        ActivityExhibitionItem a = currentConf.toExhibitonItem(userId);
        if(a!=null) {
            actExs.add(a);
        }
        return actExs;

    }




    public void syncAct(long userId) {
        List<ActivityExhibitionItem> actExtItems = this.getValidActivityExhibitionItems(userId);
        LoggerService.debug("XXXXXX -- syc act act collection send act collection act end time:{}", actExtItems.size()>0?actExtItems.get(0):-1);
        ActivityExhibitionItem item = actExtItems.size() > 0 ? actExtItems.get(0) : null;
        if (item != null) {
            CommonResponse.addUpdateView(userId, item);
            CommonResponse.get(userId).getMessage().getUpdate().actCollectionPop = isPopWindow(userId);
        }
    }


    public boolean isPopWindow(Long userId) {
        ActCollectionActivityConf conf = getCurrentConf();
        if (conf == null) {
            return false;
        }
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        UserActCollectionData userAct = ActCollectionService.instance.queryUserAct(userId, conf.getBase().getId());
        if (wu.getCityLevel() < conf.getPopMinCityLv()) {
            return false;
        }
        long now = Time.nowInt();
        int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
        if (!Time.isSameDay(now, userAct.getLastPopTime())&& conf.getServerOpenLoopDuration() + serverOpenTime > now) {
            userAct.setLastPopTime(now);
            ActCollectionService.instance.getStorageManager().update(userAct);
            return true;
        }
        return false;
    }
}
