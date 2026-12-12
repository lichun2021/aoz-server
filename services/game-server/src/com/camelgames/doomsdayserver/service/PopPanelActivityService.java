package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserPopPanelActivity;
import com.camelgames.doomsdayserver.configs.PopPanelActivityConf;
import com.camelgames.doomsdayserver.configs.PopPanelConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPopPanelActivity;
import com.camelgames.doomsdayserver.service.activity.common.PopPanelActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 活动弹板记录
 * 
 * 
 * @author liming
 * @date   2022-04-14 15:11
 */
public class PopPanelActivityService {

    public static PopPanelActivityService instance;

    private GameStorageManager storageManager;

    public PopPanelActivityService() {
        instance = this;
    }
    
    public void processLogin(UserInfo user) {
        PopPanelActivityConf actConf = PopPanelActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return;
        }
        //popPanelTimes(user, actConf);
    }

    /**
     * 玩家登录时下发弹板信息
     * 
     * @param user
     * @return
     */
    public List<ViewPopPanelActivity> getPopPanelTimes(UserInfo user) {
        PopPanelActivityConf actConf = PopPanelActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return null;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if (worldUser == null) {
            return null;
        }
        
        List<ViewPopPanelActivity> popPanelList = Lists.newArrayList();
        long actId = actConf.getBase().getId();
        List<PopPanelConf> popPanelConfList = actConf.getPopPanelConfList();
        Map<Long, UserPopPanelActivity> userPopPanelMap = findUserPopPanelActivityMap(user.getId(), actId);
        int cityLevel = worldUser.getCityLevel() + 1;
        long now = Time.nowLong();
        for (PopPanelConf conf : popPanelConfList) {
            if (cityLevel < conf.getLevel()) {
                continue;
            }
            UserPopPanelActivity userPopPanelActivity = userPopPanelMap.get(conf.getId());
            if (userPopPanelActivity != null && !canPop(conf, userPopPanelActivity, now)) {
                continue;
            }
            popPanelList.add(conf.toView(user, actConf));
        }
        if (popPanelList.isEmpty()) {
            return null;
        }
        return popPanelList;
    }
    
    /**
     * 是否需要客户端请求弹窗的协议
     * 
     * @param user
     * @return false 不用请求
     */
    public boolean checkPopPanel(UserInfo user) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if (worldUser == null) {
            return false;
        }
        PopPanelActivityConf actConf = PopPanelActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return false;
        }
        long actId = actConf.getBase().getId();
        Map<Long, UserPopPanelActivity> userPopPanelMap = findUserPopPanelActivityMap(user.getId(), actId);
        long now = Time.nowLong();
        int cityLevel = worldUser.getCityLevel() + 1;
        
        for (PopPanelConf conf : actConf.getPopPanelConfList()) {
            if (cityLevel < conf.getLevel()) {
                // 弹板的等级限制
                continue;
            }
            UserPopPanelActivity userPopPanelActivity = userPopPanelMap.get(conf.getId());
            if (userPopPanelActivity == null || canPop(conf, userPopPanelActivity, now)) {
                // 目前配置里只配一种活动，这里可以直接return
                return true;
            }
        }
        return false;
    }
    

    public List<ViewPopPanelActivity> popPanelTimes(UserInfo user, boolean click) {
        PopPanelActivityConf actConf = PopPanelActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return null;
        }
        return popPanelTimes(user, actConf, click);
    }
    
    private List<ViewPopPanelActivity> popPanelTimes(UserInfo user, PopPanelActivityConf actConf, boolean click) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        Assertion.notNull(worldUser, RPCErrorType.ErrorDataError, "user %d worldUser is null.", user.getId());
        long actId = actConf.getBase().getId();
        List<PopPanelConf> popPanelConfList = actConf.getPopPanelConfList();
        Map<Long, UserPopPanelActivity> userPopPanelMap = findUserPopPanelActivityMap(user.getId(), actId);
        long now = Time.nowLong();
        List<ViewPopPanelActivity> popPanelList = Lists.newArrayList();
        int cityLevel = worldUser.getCityLevel() + 1;
        for (PopPanelConf conf : popPanelConfList) {
            if (cityLevel < conf.getLevel()) {
                // 弹板的等级限制
                continue;
            }
            UserPopPanelActivity userPopPanelActivity = userPopPanelMap.get(conf.getId());
            if (userPopPanelActivity == null) {
                // 没有此弹板的记录 则创建记录
                userPopPanelActivity = new UserPopPanelActivity();
                userPopPanelActivity.setUserId(user.getId());
                userPopPanelActivity.setActivityId(actId);
                userPopPanelActivity.setRelatedId(conf.getId());
                userPopPanelActivity.setPopDayTimes(userPopPanelActivity.getPopDayTimes() + 1);
                userPopPanelActivity.setPopLastTime(now);
                userPopPanelActivity.setEnterTime(now);
                create(userPopPanelActivity);
                popPanelList.add(conf.toView(user, actConf));
                continue;
            }
            boolean sameDay = Time.isSameDay(userPopPanelActivity.getPopLastTime(), now);
            if (!sameDay) {
                userPopPanelActivity.setRelatedId(conf.getId());
                userPopPanelActivity.setPopDayTimes(1);
                userPopPanelActivity.setPopLastTime(now);
                update(userPopPanelActivity);
                popPanelList.add(conf.toView(user, actConf));
                continue;
            }
            if (!click && !canPop(conf, userPopPanelActivity, now)) {
                continue;
            }
            popPanelList.add(conf.toView(user, actConf));
        }
        if (popPanelList.size() > 0) {
            return popPanelList;
        }
        return null;
    }

    /**
     * 是否需要弹板（或是否需要计次）
     * @param conf
     * @param userPopPanelActivity
     * @param now
     * @return true：需要弹板或计次
     */
    private boolean canPop(PopPanelConf conf, UserPopPanelActivity userPopPanelActivity, long now) {
        // 当日是否弹过 or 活动期间累计弹出次数(固定1天1次)是否到上限
        boolean sameDay = Time.isSameDay(userPopPanelActivity.getPopLastTime(), now);
        if ((sameDay && userPopPanelActivity.getPopDayTimes() > 0)
                || userPopPanelActivity.getPopDayTimes() >= conf.getNum()) {
            return false;
        }
        return true;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserPopPanelActivity userActivityPopPanel) {
        storageManager.create(userActivityPopPanel);
    }

    public void delete(UserPopPanelActivity userActivityPopPanel) {
        storageManager.delete(userActivityPopPanel);
    }

    public UserPopPanelActivity findPanel(long userId, long activityId, GameEnums.PanelType type) {
        UserPopPanelActivity userPopPanelActivity = findUserPopPanelActivityList(userId, activityId).stream()
                .filter(panel -> panel.getType() == type.id())
                .findFirst().orElse(null);
        if (userPopPanelActivity != null && !Time.isSameDay(Time.nowLong(), userPopPanelActivity.getPopLastTime())) {
            userPopPanelActivity.setPopDayTimes(0);
            update(userPopPanelActivity);
        }
        return userPopPanelActivity;
    }

    /**
     * 当前活动下所有的弹板信息
     * 
     * @param userId
     * @param actId
     * @return
     */
    public List<UserPopPanelActivity> findUserPopPanelActivityList(long userId, long actId) {
        List<UserPopPanelActivity> entryList = storageManager.query(UserPopPanelActivity.class, userId);
        List<UserPopPanelActivity> currEntryList = Lists.newArrayList();
        for (UserPopPanelActivity ent : entryList) {
            if (ent.getActivityId() == actId) {
                currEntryList.add(ent);
            }
        }
        return currEntryList;
    }
    
    /**
     * 
     * @param userId
     * @param actId
     * @return key:关联ID
     */
    public Map<Long, UserPopPanelActivity> findUserPopPanelActivityMap(long userId, long actId) {
        List<UserPopPanelActivity> entryList = storageManager.query(UserPopPanelActivity.class, userId);
        Map<Long, UserPopPanelActivity> entryMap = Maps.newHashMap();
        for (UserPopPanelActivity ent : entryList) {
            if (ent.getActivityId() != actId) {
                continue;
            }
            entryMap.put(ent.getRelatedId(), ent);
        }
        return entryMap;
    }

    public void update(UserPopPanelActivity userActivityPopPanel) {
        storageManager.update(userActivityPopPanel);
    }
}
