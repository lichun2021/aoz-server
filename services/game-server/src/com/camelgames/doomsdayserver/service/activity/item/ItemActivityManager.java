package com.camelgames.doomsdayserver.service.activity.item;

import java.util.ArrayList;
import java.util.List;

import org.jboss.netty.util.internal.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.item.ItemActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ItemActivityMessage;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public abstract class ItemActivityManager extends ActivityManager {
    protected ConcurrentHashMap<Long, ItemActivityConf> activityConfMap = new ConcurrentHashMap<Long, ItemActivityConf>();
    protected List<ItemActivityConf> activityList = new ArrayList<ItemActivityConf>();

    protected ConcurrentHashMap<Long, ItemActivityConf> addMap = new ConcurrentHashMap<Long, ItemActivityConf>();
    // 存储oldconf,用于比较和newConf的不同
    protected ConcurrentHashMap<Long, ItemActivityConf> updateMap = new ConcurrentHashMap<Long, ItemActivityConf>();
    protected ConcurrentHashMap<Long, ItemActivityConf> deleteMap = new ConcurrentHashMap<Long, ItemActivityConf>();

    protected abstract ItemActivityConf createNewConf();

    protected abstract ItemActivityMessage getNewConfMessage();

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        ItemActivityConf config = createNewConf();
        config.setBase(newConf);
        config.init();
        if (!activityConfMap.containsKey(config.getBase().getId())) {
            if (!config.isFinished()) {
                sendActivity(config);
                addMap.put(newConf.getId(), config);
            }
        } else {
            if (!config.isFinished()) {
                sendActivity(config);
                updateMap.put(newConf.getId(), config);

            }
        }
        activityConfMap.put(config.getBase().getId(), config);
        finishedLoad();
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        if (activityConfMap.containsKey(activityConfId)) {
            deleteMap.put(activityConfId, activityConfMap.get(activityConfId));
            activityConfMap.remove(activityConfId);
            sendActRemove(activityConfId);
        }
        finishedLoad();
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        ItemActivityConf config = createNewConf();
        config.setBase(newConf);
        config.init();
        if (!activityConfMap.containsKey(config.getBase().getId())) {
            if (!config.isFinished()) {
                sendActivity(config);
                addMap.put(newConf.getId(), config);

            }
        } else {
            if (!config.isFinished()) {
                sendActivity(config);
                updateMap.put(newConf.getId(), config);

            }
        }
        activityConfMap.put(config.getBase().getId(), config);
        finishedLoad();
        return true;
    }

    @Override
    public void checkStatus() {

        int now = Time.nowInt();
        int timeBeforeOneMin = now - 60;
        for (ItemActivityConf conf : activityList) {
            if (conf.timeIsInActivity(timeBeforeOneMin) && !conf.timeIsInActivity(now)) {
                sendActRemove(conf.getId());
                deleteMap.put(conf.getId(), conf);
            }
            // 检查1分钟前未生效,但是现在生效的活动,下推配置
            if (!conf.timeIsInActivity(timeBeforeOneMin) && conf.timeIsInActivity(now)) {
                syncCreateActivityExhibition(conf);
            }
        }

        // 增加了新活动
        for (ItemActivityConf conf : addMap.values()) {
            if (conf.timeIsInActivity(Time.nowInt())) {
                syncCreateActivityExhibition(conf);
            }
        }

        // 修改活动属性
        for (ItemActivityConf oldConf : updateMap.values()) {
            ItemActivityConf currentConf = activityConfMap.get(oldConf.getBase().getId());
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
        for (ItemActivityConf oldConf : deleteMap.values()) {          
                syncDeleteActivityExhibition(oldConf);            
        }

        deleteMap.clear();
        addMap.clear();
        updateMap.clear();

    }

    protected void finishedLoad() {
        List<ItemActivityConf> tList = new ArrayList<ItemActivityConf>();
        tList.addAll(activityConfMap.values());
        activityList = tList;
    }

    protected void sendActRemove(long activityId) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, getNewConfMessage().getClass(), activityId);
        }
    }

    public List<ItemActivityMessage> getClientValidActivitys(UserInfo user) {
        List<ItemActivityMessage> list = new ArrayList<ItemActivityMessage>();
        for (ItemActivityConf conf : activityList) {
            try {
                if (conf.getBase().isValid() && conf.getBase().isVisible()) {
                    ItemActivityMessage message = conf.toMessage(user);
                    if (message != null) {
                        list.add(message);
                    } else {
                        LoggerService.error("get item exchange activity cof message is null,id=" + conf.getId() + " name=" + conf.getBase().getName());
                    }
                }
            } catch (Exception e) {
                LoggerService.error("get item exchange activity cof message error,id=" + conf.getId() + " name=" + conf.getBase().getName(), e);
            }
        }
        return list;
    }

    protected void sendActivity(ItemActivityConf activity) {
        if (activity.isFinished()) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            LoggerService.debug("update item exchange activity user:" + userId);
            CommonResponse.addUpdateView(userId, activity.toMessage(wu));
        }
    }

    protected void sendActivity(ItemActivityConf activity, UserInfo user) {
        if (activity.isFinished()) {
            return;
        }
        LoggerService.debug("update item exchange activity user:" + user.getId());
        CommonResponse.addUpdateView(user.getId(), activity.toMessage(user));
    }

    protected ItemActivityConf getConf(int activityId) {
        for (ItemActivityConf conf : activityList) {
            if (conf.getId() == activityId) {
                return conf;
            }

        }
        return null;
    }

    protected void syncDeleteActivityExhibition(ItemActivityConf conf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, conf.getBase().getId());
        }
    }

    protected void syncUpdateActivityExhibition(ItemActivityConf conf) {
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

    protected void syncCreateActivityExhibition(ItemActivityConf conf) {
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

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (ItemActivityConf conf : activityList) {
            if (conf.timeIsInActivity(Time.nowInt()) && conf.getBase().isVisible()) {
                ActivityExhibitionItem item = conf.getBase().toExhibitonItem(language);
                if (item != null) {
                    retList.add(item);
                }
            }
        }
        return retList;
    }
    
    public ItemActivityConf getCurrentActivity() {
        for (ItemActivityConf conf : activityList) {
            if (conf.getBase().isValid())
                return conf;
        }
        return null;
    }
}
