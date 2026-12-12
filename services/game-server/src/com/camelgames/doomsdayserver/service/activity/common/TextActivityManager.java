package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import org.jboss.netty.util.internal.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.TextActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class TextActivityManager extends ActivityManager {
    public static TextActivityManager instance;
    protected ConcurrentHashMap<Long, TextActivityConf> activityConfMap = new ConcurrentHashMap<Long, TextActivityConf>();
    protected ConcurrentHashMap<Long, TextActivityConf> addMap = new ConcurrentHashMap<Long, TextActivityConf>();
    protected ConcurrentHashMap<Long, TextActivityConf> updateMap = new ConcurrentHashMap<Long, TextActivityConf>();
    protected ConcurrentHashMap<Long, Long> deleteMap = new ConcurrentHashMap<Long, Long>();
    int lastCheckTime = 0;

    public TextActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.TextActivity;
    }

    @Override
    public void checkStatus() {
        int now = Time.nowInt();
        for (TextActivityConf conf : activityConfMap.values()) {
            // 结束了的活动但没下发 的
            if (!conf.timeIsInActivity(now) && conf.timeIsInActivity(lastCheckTime)) {
                removeActivityConf(conf.getBase().getId());
            } else if (!conf.timeIsInActivity(lastCheckTime) && conf.timeIsInActivity(now)) {
                // 检查1分钟前未生效,但是现在生效的活动,下推配置
                syncCreateActivityExhibition(conf);
            } else if (conf.timeIsInActivity(now) && updateMap.containsKey(conf.getId())) {
                syncUpdateActivityExhibition(conf);
            } else if (conf.timeIsInActivity(now) && addMap.containsKey(conf.getId())) {
                syncCreateActivityExhibition(conf);
            }
        }

        for (long id : deleteMap.keySet()) {
            syncDeleteActivityExhibition(id);
        }

        deleteMap.clear();
        addMap.clear();
        updateMap.clear();
        lastCheckTime = now;
    }

    private void syncDeleteActivityExhibition(long id) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, id);
        }
    }

    private void syncUpdateActivityExhibition(TextActivityConf conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = conf.getBase().toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addUpdateView(userId, item);
            }
        }

    }

    private void syncCreateActivityExhibition(TextActivityConf conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = conf.getBase().toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }

    }

    /**
     * 新添加的活动
     */
    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        return updateActivityConf(newConf);
    }

    /**
     * 手动下线
     * */
    @Override
    public boolean removeActivityConf(long activityConfId) {
        if (lastCheckTime == 0 || activityConfMap.containsKey(activityConfId)) {
            deleteMap.put(activityConfId, activityConfId);
        }
        activityConfMap.remove(activityConfId);
        return true;
    }

    /**
     * 修改的活动
     */
    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        TextActivityConf conf = new TextActivityConf(newConf);
        conf.setBase(newConf);
        if (!activityConfMap.containsKey(conf.getBase().getId())) {
            addMap.put(newConf.getId(), conf);
        } else {
            updateMap.put(newConf.getId(), conf);
        }
        activityConfMap.put(conf.getBase().getId(), conf);
        return true;
    }


    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (TextActivityConf conf : activityConfMap.values()) {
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
