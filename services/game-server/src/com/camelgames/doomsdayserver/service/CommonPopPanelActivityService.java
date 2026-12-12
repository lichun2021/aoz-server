package com.camelgames.doomsdayserver.service;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserPopPanelActivity;
import com.camelgames.doomsdayserver.configs.CommonPopPanelActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCommonPopPanel;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.common.CommonPopPanelActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class CommonPopPanelActivityService {

    public static CommonPopPanelActivityService instance;

    private GameStorageManager storageManager;

    public CommonPopPanelActivityService() {
        instance = this;
    }

    public void processLogin(UserInfo user) {

    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public ViewCommonPopPanel getPanelView(UserInfo user, int type) {
        CommonPopPanelActivityConf activityConf = CommonPopPanelActivityManager.instance.getCurrentConf(type);
        ViewCommonPopPanel view = null;
        if (!activityConf.isViewValid(user.getId())) {
            return view;
        }
        switch (IdEnum.get(GameEnums.PanelType.class, type)) {
            case City: {
                view = activityConf.toView(user.getLanguage());
                break;
            }
            case Celebration:
            case HeroSkin: {
                view = activityConf.toView(user.getLanguage());
                break;
            }
        }
        return view;
    }

    public boolean needPop(long userId, CommonPopPanelActivityConf activityConf) {
        UserPopPanelActivity userPanel = PopPanelActivityService.instance.findPanel(userId, activityConf.id(), activityConf.getType());
        return needPop(userPanel, activityConf);
    }

    public boolean needPop(UserPopPanelActivity userPanel, CommonPopPanelActivityConf activityConf) {
        return activityConf.getTimes() > 0
                && (userPanel == null
                    || (userPanel != null
                        && ((Time.isSameDay(Time.nowLong(), userPanel.getPopLastTime()) && userPanel.getPopDayTimes() < activityConf.getTimes())
                            || !Time.isSameDay(Time.nowLong(), userPanel.getPopLastTime()))));
    }

    public boolean recordTimes(UserInfo user, Integer panelTypeId) {
        CommonPopPanelActivityConf currentConf = CommonPopPanelActivityManager.instance.getCurrentConf(panelTypeId);
        if (currentConf == null) {
            LoggerService.error("user %d common panel type id %d error", user.getId(), panelTypeId);
            return false;
        }
        GameEnums.PanelType type = IdEnum.get(GameEnums.PanelType.class, panelTypeId);
        UserPopPanelActivity userPanel = PopPanelActivityService.instance.findPanel(user.getId(), currentConf.id(), type);
        if (!needPop(userPanel, currentConf)) {
            return false;
        }
        if (userPanel == null) {
            userPanel = new UserPopPanelActivity();
            userPanel.setUserId(user.getId());
            userPanel.setActivityId(currentConf.id());
            userPanel.setEnterTime(Time.nowLong());
            userPanel.setType(type.id());
            PopPanelActivityService.instance.create(userPanel);
        }
        userPanel.setPopDayTimes(userPanel.getPopDayTimes() + 1);
        userPanel.setPopLastTime(Time.nowLong());
        PopPanelActivityService.instance.update(userPanel);
        CommonResponse.getUpdate(user.getId()).commonPopPanel = CommonPopPanelActivityService.instance.checkPanel(user);
        return true;
    }

    public List<Integer> checkPanel(UserInfo user) {
        List<Integer> states = Lists.newArrayList();
        List<CommonPopPanelActivityConf> activityConfs = CommonPopPanelActivityManager.instance.getCurrentConfs();
        for (CommonPopPanelActivityConf activityConf : activityConfs) {
            if (activityConf.getType().equals(GameEnums.PanelType.City)) {
                // 不会自动弹出，需要玩家点击活动图标
                continue;
            }
            if (needPop(user.getId(), activityConf)) {
                states.add(activityConf.getType().id());
            }
        }
        return states;
    }
}