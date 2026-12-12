package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserFollowCamelActivity;
import com.camelgames.doomsdayserver.service.activity.common.FollowCamelActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.FollowCamelActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class FollowCamelService {

    public static FollowCamelService instance;

    private GameStorageManager storageManager;

    public FollowCamelService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createFollow(UserFollowCamelActivity follow) {
        this.storageManager.create(follow);
    }

    public void updateFollow(UserFollowCamelActivity follow) {
        this.storageManager.update(follow);
    }

    public void deleteFollow(UserFollowCamelActivity follow) {
        this.storageManager.delete(follow);
    }

    public List<UserFollowCamelActivity> findFollowList(long userId) {
        return this.storageManager.query(UserFollowCamelActivity.class, userId);
    }

    public UserFollowCamelActivity findFollow(long userId, long activityId) {
        List<UserFollowCamelActivity> list = this.findFollowList(userId);
        for (UserFollowCamelActivity l : list) {
            if (l.getActivityId() == activityId) {
                return l;
            }
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        for (FollowCamelActivityConf conf : FollowCamelActivityManager.instance.getCurActs()) {
            UserFollowCamelActivity follow = this.findFollow(user.getId(), conf.getId());
            if (follow == null) {
                follow = new UserFollowCamelActivity();
                follow.setUserId(user.getId());
                follow.setActivityId(conf.getId());
                follow.setEnterTime(Time.nowLong());
                follow.setFollowTime(0);
                follow.setRewardTime(0);
                this.createFollow(follow);
            }
        }
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        List<UserFollowCamelActivity> follows = this.findFollowList(userId);
        for (UserFollowCamelActivity follow : follows) {
            if (follow.isFollow() && !follow.isReward()) {
                FollowCamelActivityConf conf = FollowCamelActivityManager.instance.getActById(follow.getActivityId());
                if (conf != null && conf.isStarted() && !conf.isFinished()) {
                    list.add(follow.getActivityId());
                    list.add(1l);
                }
            }
        }
        return list;
    }

}
