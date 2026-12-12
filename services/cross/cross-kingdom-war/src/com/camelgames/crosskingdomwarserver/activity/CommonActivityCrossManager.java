package com.camelgames.crosskingdomwarserver.activity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;
import org.jboss.netty.util.internal.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;

public abstract class CommonActivityCrossManager {
    protected Map<Long, CommonActivityConf> activityConfMap = new ConcurrentHashMap<>();
    protected List<CommonActivityConf> activityList = new ArrayList<>();

    public abstract ActivityType getType();

    public abstract CommonActivityConf createConf(ActivityBaseConf newConf);

    public void addToManager(CommonActivityConf conf) {
        activityConfMap.put(conf.getBase().getId(), conf);

        finishedLoad();
    }

    public void finishedLoad() {
        activityList = Lists.newArrayList(activityConfMap.values());
    }

}
