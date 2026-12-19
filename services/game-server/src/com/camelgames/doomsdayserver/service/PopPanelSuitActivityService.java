package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserPopPanelSuitActivity;
import com.camelgames.doomsdayserver.configs.PopPanelSuitActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPopPanelSuit;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewPopPanelSuitAct;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.common.PopPanelSuitActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.collections.CollectionUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class PopPanelSuitActivityService {

    public static PopPanelSuitActivityService instance;

    private GameStorageManager storageManager;

    public PopPanelSuitActivityService() {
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

    public void create(UserPopPanelSuitActivity userPopPanelSuitActivity) {
        storageManager.create(userPopPanelSuitActivity);
    }

    public void delete(UserPopPanelSuitActivity userPopPanelSuitActivity) {
        storageManager.delete(userPopPanelSuitActivity);
    }

    public UserPopPanelSuitActivity getUserPopPanelSuitActivity(long userId, long aid) {
        List<UserPopPanelSuitActivity> entryList = storageManager.query(UserPopPanelSuitActivity.class, userId);
        for (UserPopPanelSuitActivity entry : entryList) {
            if (entry.getActivityId() == aid) {
                return entry;
            }
        }
        return null;
    }

    public UserPopPanelSuitActivity getOrCreateUserPopPanelSuitActivity(long userId, long aid) {
        UserPopPanelSuitActivity userAct = getUserPopPanelSuitActivity(userId, aid);
        if (userAct == null) {
            userAct = new UserPopPanelSuitActivity();
            userAct.setUserId(userId);
            userAct.setActivityId(aid);
            userAct.setEnterTime(Time.nowLong());
            create(userAct);
        }
        return userAct;
    }

    public void update(UserPopPanelSuitActivity userPopPanelSuitActivity) {
        storageManager.update(userPopPanelSuitActivity);
    }

    public void addSuitPart(long userId, List<Reward> rewards) {
        PopPanelSuitActivityConf actConf = PopPanelSuitActivityManager.instance.getCurrentActConf();
        if (actConf == null || !actConf.isLevelValid(userId) || rewards.isEmpty()) {
            return;
        }
        Set<Integer> gidSet = Sets.newHashSet();
        for (Reward reward : rewards) {
            Optional<PopPanelSuitActivityConf.PopPanelSuitConf> confOpt = actConf.getSuitConfList().stream().filter(part -> {
                return part.getGid() == reward.getId();
            }).findAny();
            if (confOpt.isPresent()) {
                gidSet.add(reward.getId());
            }
        }
        if (gidSet.isEmpty()) {
            return;
        }
        UserPopPanelSuitActivity userAct = getOrCreateUserPopPanelSuitActivity(userId, actConf.id());
        if (userAct.getSuitParts().containsAll(gidSet)) {
            return;
        }
        userAct.getSuitParts().addAll(gidSet);
        update(userAct);
        CommonResponse.getUpdate(userId).viewPopPanelSuitAct = getSuitView(userId);
    }

    public ViewPopPanelSuitAct getSuitView(long userId) {
        PopPanelSuitActivityConf actConf = PopPanelSuitActivityManager.instance.getCurrentActConf();
        if (actConf == null || !actConf.isLevelValid(userId)) {
            return null;
        }
        ViewPopPanelSuitAct viewAct = new ViewPopPanelSuitAct();
        viewAct.suitGid = actConf.getDecoGid();
        UserPopPanelSuitActivity userAct = getUserPopPanelSuitActivity(userId, actConf.id());
        List<ViewPopPanelSuit> viewList = Lists.newArrayList();
        for (PopPanelSuitActivityConf.PopPanelSuitConf suitConf : actConf.getSuitConfList()) {
            ViewPopPanelSuit view = suitConf.toView();
            viewList.add(view);
            if (userAct != null && userAct.getSuitParts().contains(suitConf.getGid())) {
                view.get = 1;
            }
        }
        viewAct.viewPopPanelSuits = viewList;
        viewAct.isComplete = userAct == null ? false : CollectionUtils.intersection(actConf.getSuitConfList(), userAct.getSuitParts()).size() == actConf.getSuitConfList().size();
        viewAct.suitRewards = com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.getDefaultPopPanelSuitRewards();
        viewAct.suitRewardGot = Boolean.valueOf(com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.isPopPanelSuitRewardGot(userId));
        return viewAct;
    }

    public void popWindow(UserInfo user) {
        PopPanelSuitActivityConf actConf = PopPanelSuitActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return;
        }
        if (!canPopPenal(user)) {
            return;
        }
        UserPopPanelSuitActivity userAct = getOrCreateUserPopPanelSuitActivity(user.getId(), actConf.id());
        userAct.setPopTime(Time.nowLong());
        update(userAct);
    }

    public boolean canPopPenal(UserInfo user) {
        PopPanelSuitActivityConf actConf = PopPanelSuitActivityManager.instance.getCurrentActConf();
        if (actConf == null || !actConf.isLevelValid(user.getId())) {
            return false;
        }
        UserPopPanelSuitActivity userAct = getUserPopPanelSuitActivity(user.getId(), actConf.id());
        ViewPopPanelSuitAct suitView = getSuitView(user.getId());
        if ((userAct!=null && Time.isSameDay(Time.nowLong(), userAct.getPopTime())) || (suitView != null && suitView.isComplete)) {
            return false;
        }
        return true;
    }
}
