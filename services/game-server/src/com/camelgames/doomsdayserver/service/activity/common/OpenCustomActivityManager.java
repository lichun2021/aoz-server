package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenCustomActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenCustomActivity;
import com.camelgames.doomsdayserver.configs.CustomPaymentConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ClearOpenActEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.OpenCustomActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class OpenCustomActivityManager extends ActivityManager {

    public static OpenCustomActivityManager instance;

    private Map<String, Map<Integer, CustomPaymentConf>> customChannelMap = Maps.newConcurrentMap();
    private Map<String, CustomPaymentConf> customConfMap = Maps.newConcurrentMap();

    public Map<String, Map<Integer, CustomPaymentConf>> getCustomChannelMap() {
        return customChannelMap;
    }

    public Map<String, CustomPaymentConf> getCustomConfMap() {
        return customConfMap;
    }

    public OpenCustomActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<OpenCustomActivityConf> activityList = new CopyOnWriteArrayList<OpenCustomActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.OpenCustom;
    }

    @Override
    public void checkStatus() {
        buildPackageConfigs();
    }

    private void buildPackageConfigs() {
        Map<String, Map<Integer, CustomPaymentConf>> channelMap = Maps.newConcurrentMap();
        Map<String, CustomPaymentConf> confMap = Maps.newConcurrentMap();
        for (ActivityBaseConf activityConf : ActivityConfManager.instance.getActivityConfMap().values()) {
            if (activityConf.getType() != this.getType())
                continue;
            OpenCustomActivityConf act = new OpenCustomActivityConf(activityConf);
            for (CustomPaymentConf rule : act.getRuleList()) {
                confMap.put(rule.getConfKey(), rule);
                Map<Integer, CustomPaymentConf> temp = channelMap.get(rule.getPaymentChannel());
                if (temp == null) {
                    temp = Maps.newConcurrentMap();
                    channelMap.put(rule.getPaymentChannel(), temp);
                }
                temp.put(rule.getGid(), rule);
            }
        }
        customChannelMap = channelMap;
        customConfMap = confMap;
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        OpenCustomActivityConf conf = new OpenCustomActivityConf(newConf);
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
        OpenCustomActivityConf removeConf = null;
        for (OpenCustomActivityConf conf : activityList) {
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
        return new ArrayList<ActivityExhibitionItem>();
    }

    protected void removeActivity(OpenCustomActivityConf removeConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, removeConf.getId());
        }
    }

    public OpenCustomActivityConf getActByCreateTime(int createTime) {
        for (OpenCustomActivityConf act : activityList) {
            if (Time.nowLong() - ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second >= (act.getFinishHour() + act.getBeginHour() + 24) * Time.Hour)
                continue;
            if (act.isStarted() && ActivityConfManager.instance.getServerLoopOpenTime() <= createTime && createTime <= ActivityConfManager.instance.getServerLoopOpenTime() + act.getBeginHour()
                    * 3600) {
                return act;
            }
        }
        return null;
    }

    public OpenCustomActivityConf getActById(long id) {
        for (OpenCustomActivityConf act : activityList) {
            if (act.getId() == id) {
                return act;
            }
        }
        return null;
    }

    public ActivityExhibitionItem getCurrentActItem(UserInfo user) {
        List<UserOpenCustomActivity> customs = OpenCustomActivityService.instance.findCustoms(user.getId());
        UserOpenCustomActivity custom = null;
        for (UserOpenCustomActivity temp : customs) {
            if (temp.hasRewarded())
                continue;
            custom = temp;
        }
        if (custom == null)
            return null;
        OpenCustomActivityConf act = this.getActById(custom.getActivityId());
        if (act == null)
            return null;

        ActivityExhibitionItem item = act.toExhibitonItem(user.getLanguage());
        long endTime = custom.getEnterTime() + act.getFinishHour() * Time.Hour;
        if (Time.nowLong() >= endTime)
            return null;
        item.endTime = (int) (endTime / Time.Second);
        ScheduleEventManager.instance.submit(new ClearOpenActEvent(user.getId(), custom.getActivityId(), endTime));
        return item;
    }

    public List<Integer> getCustomGids() {
        List<Integer> gids = Lists.newArrayList();
        for (CustomPaymentConf conf : this.customConfMap.values()) {
            if (gids.contains(conf.getGid()))
                continue;
            gids.add(conf.getGid());
        }
        return gids;
    }

    public boolean isValidOpenCustomProductId(String productId, int gid) {
        for (CustomPaymentConf conf : this.customConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId) && conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

}
