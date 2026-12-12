package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import org.jboss.netty.util.internal.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CityMineAddActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CityMineExtraActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.FestivalOrnamentActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.KillMonsterAddActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.KillMonsterExtraActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LoginRewardActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MapMineAddActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.MapMineExtraActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.NPC4ExtraActivityConf;
import com.camelgames.doomsdayserver.bean.activity.item.LabaActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public abstract class CommonActivityManager extends ActivityManager {
    protected ConcurrentHashMap<Long, CommonActivityConf> activityConfMap = new ConcurrentHashMap<Long, CommonActivityConf>();
    protected List<CommonActivityConf> activityList = new ArrayList<CommonActivityConf>();
    protected ConcurrentHashMap<Long, CommonActivityConf> addMap = new ConcurrentHashMap<Long, CommonActivityConf>();
    // 存储oldconf,用于比较和newConf的不同
    protected ConcurrentHashMap<Long, CommonActivityConf> updateMap = new ConcurrentHashMap<Long, CommonActivityConf>();
    protected ConcurrentHashMap<Long, CommonActivityConf> deleteMap = new ConcurrentHashMap<Long, CommonActivityConf>();

    @Override
    public abstract ActivityType getType();

    @Override
    public void checkStatus() {
        int now = Time.nowInt();
        int timeBeforeOneMin = now - 60;
        for (CommonActivityConf conf : activityList) {
            if (conf.isFinished()) {
                removeActivityConf(conf.getBase().getId());
            }

            // 检查1分钟前未生效,但是现在生效的活动,下推配置
            if (!conf.timeIsInActivity(timeBeforeOneMin) && conf.timeIsInActivity(now)) {
                syncCreateActivityExhibition(conf);
            }
        }

        // 增加了新活动
        for (CommonActivityConf conf : addMap.values()) {
            if (conf.timeIsInActivity(Time.nowInt())) {
                syncCreateActivityExhibition(conf);
            }
        }

        // 修改活动属性
        for (CommonActivityConf oldConf : updateMap.values()) {
            CommonActivityConf currentConf = getCommonActivityById(oldConf.getBase().getId());
            if (currentConf == null) {
                syncDeleteActivityExhibition(oldConf);
                continue;
            } else {
                // 生效到不生效
                if (!currentConf.timeIsInActivity(Time.nowInt()) && oldConf.timeIsInActivity(Time.nowInt())) {
                    syncDeleteActivityExhibition(oldConf);
                } else if (!oldConf.timeIsInActivity(Time.nowInt()) && currentConf.timeIsInActivity(Time.nowInt())) {
                    // 不生效到生效
                    syncCreateActivityExhibition(currentConf);
                } else if (currentConf.timeIsInActivity(Time.nowInt())) {
                    // 一致生效
                    syncUpdateActivityExhibition(oldConf);
                }
            }
        }

        // 对应将状态改为审核状态
        for (CommonActivityConf oldConf : deleteMap.values()) {
            if (oldConf.timeIsInActivity(Time.nowInt())) {
                syncDeleteActivityExhibition(oldConf);
            }
        }

        deleteMap.clear();
        addMap.clear();
        updateMap.clear();

    }

    private void finishedLoad() {
        List<CommonActivityConf> tList = new ArrayList<CommonActivityConf>();
        for (CommonActivityConf conf : activityList) {
            if (!activityConfMap.containsKey(conf.getBase().getId()) && conf.isFinished()) {
                tList.add(conf);
            }
        }
        tList.addAll(activityConfMap.values());
        activityList = tList;
    }

    protected CommonActivityConf getCommonActivityById(long activityId) {
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getBase().getId() == activityId) {
                return activityList.get(i);
            }
        }
        return null;
    }

    protected void syncDeleteActivityExhibition(CommonActivityConf conf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, conf.getBase().getId());
        }
    }

    protected void syncUpdateActivityExhibition(CommonActivityConf conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null) {
                CommonResponse.addUpdateView(userId, item);
            }
        }

    }

    protected void syncCreateActivityExhibition(CommonActivityConf conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        CommonActivityConf conf = createConf(newConf);
        conf.setBase(newConf);
        conf.init();
        if (!activityConfMap.containsKey(conf.getBase().getId())) {
            addMap.put(newConf.getId(), conf);
        } else {
            updateMap.put(newConf.getId(), activityConfMap.get(conf.getBase().getId()));
        }
        activityConfMap.put(conf.getBase().getId(), conf);
        finishedLoad();
        onAddOrUpdateConf(conf);
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        if (activityConfMap.containsKey(activityConfId)) {
            deleteMap.put(activityConfId, activityConfMap.get(activityConfId));
            activityConfMap.remove(activityConfId);
            sendActRemove(activityConfId);
            finishedLoad();
        }

        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        CommonActivityConf conf = createConf(newConf);
        conf.setBase(newConf);
        conf.init();
        if (!activityConfMap.containsKey(conf.getBase().getId())) {
            addMap.put(newConf.getId(), conf);
        } else {
            updateMap.put(newConf.getId(), conf);
        }
        activityConfMap.put(conf.getBase().getId(), conf);
        finishedLoad();
        onAddOrUpdateConf(conf);
        return true;
    }

    protected void onAddOrUpdateConf(CommonActivityConf conf) {

    }

    public void sendActRemove(long activityId) {

    }

    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        if (newConf.getType() == ActivityType.cityMineAdd) {
            return new CityMineAddActivityConf();
        } else if (newConf.getType() == ActivityType.cityMineExtra) {
            return new CityMineExtraActivityConf();
        } else if (newConf.getType() == ActivityType.mapMineAdd) {
            return new MapMineAddActivityConf();
        } else if (newConf.getType() == ActivityType.mapMineExtra) {
            return new MapMineExtraActivityConf();
        } else if (newConf.getType() == ActivityType.killMonsterAdd) {
            return new KillMonsterAddActivityConf();
        } else if (newConf.getType() == ActivityType.killMonsterExtra) {
            return new KillMonsterExtraActivityConf();
        } else if (newConf.getType() == ActivityType.RuinsExtra) {
            return new NPC4ExtraActivityConf();
        } else if (newConf.getType() == ActivityType.loginReward) {
            return new LoginRewardActivityConf();
        } else if (newConf.getType() == ActivityType.Laba) {
            return new LabaActivityConf();
        } else if (newConf.getType() == ActivityType.FestivalOrnament) { 
            return new FestivalOrnamentActivityConf(); 
        } else {
            return null;
        }

    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (CommonActivityConf conf : activityList) {
            if (conf.timeIsInActivity(Time.nowInt()) && conf.getBase().isVisible()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(language);
                if (item != null) {
                    retList.add(item);
                }
            }
        }
        return retList;

    }
}
